package com.pet.module.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.module.booking.dto.BookingCreateDTO;
import com.pet.module.booking.dto.BookingRescheduleDTO;
import com.pet.module.booking.dto.ServiceCompleteDTO;
import com.pet.module.booking.entity.ServiceBooking;
import com.pet.module.booking.enums.BookingStatusEnum;
import com.pet.module.booking.event.BookingCompletedEvent;
import com.pet.module.booking.mapper.ServiceBookingMapper;
import com.pet.module.booking.service.BookingService;
import com.pet.module.booking.vo.BookingVO;
import com.pet.module.store.service.StoreService;
import com.pet.module.pet.service.PetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final ServiceBookingMapper bookingMapper;
    private final StoreService storeService;
    private final PetService petService;
    private final StringRedisTemplate redisTemplate;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    private DefaultRedisScript<Long> deductScript;
    private DefaultRedisScript<Long> rollbackScript;

    @PostConstruct
    public void init() {
        deductScript = new DefaultRedisScript<>();
        deductScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/slot_deduct.lua")));
        deductScript.setResultType(Long.class);

        rollbackScript = new DefaultRedisScript<>();
        rollbackScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/slot_rollback.lua")));
        rollbackScript.setResultType(Long.class);
    }

    @Override
    @Transactional
    public BookingVO createBooking(Long userId, BookingCreateDTO dto) {
        // 1. Redis Lua 原子扣减时段库存（Redis 不可用时跳过）
        String slotTime = dto.getTimeStart() + "-" + dto.getTimeEnd();
        String slotKey = String.format("booking:slot:%d:%s:%s",
                dto.getStoreId(), dto.getBookingDate(), slotTime);

        boolean redisAvailable = true;
        try {
            Long result = redisTemplate.execute(deductScript,
                    Collections.singletonList(slotKey), "1");
            if (result != null && result < 0) {
                throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "该时段已约满");
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Redis 不可用，跳过时段库存检查: {}", e.getMessage());
            redisAvailable = false;
        }

        try {
            // 2. DB 插入预约记录（唯一索引 uk_store_date_time 兜底）
            ServiceBooking booking = new ServiceBooking();
            booking.setId(SnowflakeIdUtil.nextId());
            booking.setUserId(userId);
            booking.setStoreId(dto.getStoreId());
            booking.setPetId(dto.getPetId());
            booking.setServiceType(dto.getServiceType());
            booking.setBookingDate(dto.getBookingDate());
            booking.setTimeStart(dto.getTimeStart());
            booking.setTimeEnd(dto.getTimeEnd());
            booking.setStatus(BookingStatusEnum.PENDING_CONFIRM.getCode());
            bookingMapper.insert(booking);

            return toVO(booking);

        } catch (DuplicateKeyException e) {
            if (redisAvailable) {
                redisTemplate.execute(rollbackScript, Collections.singletonList(slotKey), "1");
            }
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "该时段已被抢占，请刷新后重试");
        } catch (Exception e) {
            if (redisAvailable) {
                redisTemplate.execute(rollbackScript, Collections.singletonList(slotKey), "1");
            }
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "预约失败，请稍后重试");
        }
    }

    private static final int DEFAULT_SLOT_CAPACITY = 10;
    private static final List<String> DEFAULT_TIME_SLOTS = List.of(
            "09:00-11:00", "11:00-13:00", "14:00-16:00", "16:00-18:00");

    @Override
    public List<java.util.Map<String, Object>> getAvailableSlots(Long storeId, LocalDate date) {
        List<java.util.Map<String, Object>> slots = new java.util.ArrayList<>();
        for (String slot : DEFAULT_TIME_SLOTS) {
            int available = DEFAULT_SLOT_CAPACITY;
            try {
                String key = String.format("booking:slot:%d:%s:%s", storeId, date.toString(), slot);
                redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(DEFAULT_SLOT_CAPACITY));
                String val = redisTemplate.opsForValue().get(key);
                if (val != null) available = Integer.parseInt(val);
            } catch (Exception e) {
                // Redis 不可用时使用默认容量
                log.warn("Redis 不可用，使用默认时段容量: {}", e.getMessage());
            }

            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("time", slot);
            map.put("available", available > 0);
            map.put("remaining", available);
            slots.add(map);
        }
        return slots;
    }

    @Override
    public BookingVO getById(Long userId, Long bookingId) {
        ServiceBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null || !booking.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        return toVO(booking);
    }

    @Override
    public List<BookingVO> getList(Long userId) {
        List<ServiceBooking> bookings = bookingMapper.selectList(
                new LambdaQueryWrapper<ServiceBooking>()
                        .eq(ServiceBooking::getUserId, userId)
                        .orderByDesc(ServiceBooking::getCreateTime)
        );
        return bookings.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void completeService(Long bookingId, ServiceCompleteDTO dto) {
        ServiceBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (booking.getStatus() != BookingStatusEnum.IN_SERVICE.getCode()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "当前预约状态不可完工");
        }
        booking.setStatus(BookingStatusEnum.COMPLETED.getCode());
        booking.setCompleteTime(LocalDateTime.now());
        try {
            booking.setCompletionPhotos(objectMapper.writeValueAsString(dto.getCompletionPhotos()));
        } catch (JsonProcessingException e) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "完工照数据格式错误");
        }
        booking.setCompletionNote(dto.getCompletionNote());
        bookingMapper.updateById(booking);

        eventPublisher.publishEvent(new BookingCompletedEvent(
                booking.getId(), booking.getOrderId(), booking.getUserId(), booking.getServiceType()));
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long bookingId) {
        ServiceBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null || !booking.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (booking.getStatus() != BookingStatusEnum.PENDING_CONFIRM.getCode()
                && booking.getStatus() != BookingStatusEnum.CONFIRMED.getCode()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "当前预约状态不可取消");
        }
        String slotKey = String.format("booking:slot:%d:%s:%s",
                booking.getStoreId(), booking.getBookingDate(), booking.getTimeStart());
        redisTemplate.execute(rollbackScript, Collections.singletonList(slotKey), "1");
        booking.setStatus(BookingStatusEnum.CANCELLED.getCode());
        bookingMapper.updateById(booking);
    }

    @Override
    @Transactional
    public void reschedule(Long userId, Long bookingId, BookingRescheduleDTO dto) {
        ServiceBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null || !booking.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (booking.getStatus() != BookingStatusEnum.PENDING_CONFIRM.getCode()
                && booking.getStatus() != BookingStatusEnum.CONFIRMED.getCode()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "当前预约状态不可改期");
        }

        // 1. 扣减新时段 Redis 库存（Lua 原子）
        String newSlotKey = String.format("booking:slot:%d:%s:%s",
                booking.getStoreId(), dto.getNewDate(), dto.getNewTimeStart());
        Long result = redisTemplate.execute(deductScript, Collections.singletonList(newSlotKey), "1");
        if (result == null || result < 0) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "新时段已约满");
        }

        try {
            // 2. 回滚旧时段 Redis 库存
            String oldSlotKey = String.format("booking:slot:%d:%s:%s",
                    booking.getStoreId(), booking.getBookingDate(), booking.getTimeStart());
            redisTemplate.execute(rollbackScript, Collections.singletonList(oldSlotKey), "1");

            // 3. 更新 DB
            booking.setBookingDate(dto.getNewDate());
            booking.setTimeStart(dto.getNewTimeStart());
            booking.setTimeEnd(dto.getNewTimeEnd());
            bookingMapper.updateById(booking);

        } catch (Exception e) {
            // 回滚新时段 Redis
            redisTemplate.execute(rollbackScript, Collections.singletonList(newSlotKey), "1");
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "改期失败，请稍后重试");
        }
    }

    @Override
    public Long countByDate(LocalDate date) {
        return bookingMapper.selectCount(
                new LambdaQueryWrapper<ServiceBooking>()
                        .eq(ServiceBooking::getBookingDate, date));
    }

    @Override
    public Long countByStoreId(Long storeId) {
        return bookingMapper.selectCount(
                new LambdaQueryWrapper<ServiceBooking>()
                        .eq(ServiceBooking::getStoreId, storeId));
    }

    @Override
    public List<BookingVO> getByStoreId(Long storeId) {
        List<ServiceBooking> bookings = bookingMapper.selectList(
                new LambdaQueryWrapper<ServiceBooking>()
                        .eq(ServiceBooking::getStoreId, storeId)
                        .orderByDesc(ServiceBooking::getCreateTime));
        return bookings.stream().map(this::toVO).collect(Collectors.toList());
    }

    private BookingVO toVO(ServiceBooking booking) {
        BookingVO vo = new BookingVO();
        vo.setId(booking.getId());
        vo.setOrderId(booking.getOrderId());
        vo.setUserId(booking.getUserId());
        vo.setStoreId(booking.getStoreId());
        vo.setPetId(booking.getPetId());
        vo.setServiceType(booking.getServiceType());
        vo.setBookingDate(booking.getBookingDate());
        vo.setTimeStart(booking.getTimeStart());
        vo.setTimeEnd(booking.getTimeEnd());
        vo.setStatus(booking.getStatus());
        vo.setCheckinTime(booking.getCheckinTime());
        vo.setCompleteTime(booking.getCompleteTime());
        vo.setCreateTime(booking.getCreateTime());

        // 通过 StoreService 接口查询门店名称（不直接注入 StoreMapper，遵守模块边界）
        vo.setStoreName(storeService.getNameById(booking.getStoreId()));
        vo.setPetName(petService.getNameById(booking.getPetId()));

        return vo;
    }
}
