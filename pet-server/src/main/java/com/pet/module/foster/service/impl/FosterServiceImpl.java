package com.pet.module.foster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.common.exception.BizException;
import com.pet.common.util.SnowflakeIdUtil;
import com.pet.common.vo.PageVO;
import com.pet.module.foster.dto.FosterCheckinDTO;
import com.pet.module.foster.dto.FosterQueryDTO;
import com.pet.module.foster.entity.FosterLog;
import com.pet.module.foster.entity.FosterRecord;
import com.pet.module.foster.enums.FosterStatusEnum;
import com.pet.module.foster.event.FosterSettlementEvent;
import com.pet.module.foster.mapper.FosterLogMapper;
import com.pet.module.foster.mapper.FosterRecordMapper;
import com.pet.module.foster.service.FosterService;
import com.pet.module.foster.vo.FosterAdminVO;
import com.pet.module.foster.vo.FosterDetailVO;
import com.pet.module.foster.vo.FosterLogVO;
import com.pet.module.foster.vo.FosterRecordVO;
import com.pet.module.foster.vo.FosterReportVO;
import com.pet.module.foster.vo.FosterSettlementVO;
import com.pet.module.notification.service.NotificationService;
import com.pet.module.order.entity.Order;
import com.pet.module.order.enums.OrderStatusEnum;
import com.pet.module.order.enums.OrderTypeEnum;
import com.pet.module.order.mapper.OrderMapper;
import com.pet.module.pet.service.PetService;
import com.pet.module.store.service.StoreService;
import com.pet.module.store.vo.StoreVO;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FosterServiceImpl implements FosterService {

    private final FosterRecordMapper fosterRecordMapper;
    private final FosterLogMapper fosterLogMapper;
    private final OrderMapper orderMapper;
    private final NotificationService notificationService;
    private final StoreService storeService;
    private final PetService petService;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    private static final BigDecimal OVERTIME_RATE = new BigDecimal("1.5");

    @Override
    @Transactional
    public FosterRecordVO checkin(Long userId, FosterCheckinDTO dto) {
        // 校验门店存在
        StoreVO store = storeService.getById(dto.getStoreId());
        if (store == null) {
            throw new BizException("门店不存在");
        }

        // 校验日期：退房日期必须晚于入住日期
        if (!dto.getExpectedCheckOutDate().isAfter(dto.getCheckInDate())) {
            throw new BizException("预计退房日期必须晚于入住日期");
        }

        // FIXED by Claude: 使用 FosterStatusEnum 替代硬编码
        // 校验该宠物当前是否有进行中的寄养记录（防重复入住）
        Long activeCount = fosterRecordMapper.selectCount(
                new LambdaQueryWrapper<FosterRecord>()
                        .eq(FosterRecord::getUserId, userId)
                        .eq(FosterRecord::getPetId, dto.getPetId())
                        .in(FosterRecord::getStatus, List.of(
                                FosterStatusEnum.PENDING_CHECKIN.getCode(),
                                FosterStatusEnum.FOSTERING.getCode()))
        );
        if (activeCount > 0) {
            throw new BizException("该宠物已有进行中的寄养记录");
        }

        // 计算预计费用：dailyFee × 天数
        long days = ChronoUnit.DAYS.between(dto.getCheckInDate(), dto.getExpectedCheckOutDate());
        BigDecimal expectedFee = dto.getDailyFee().multiply(BigDecimal.valueOf(days));

        // 创建寄养记录，初始状态 = 10（待入住）
        FosterRecord record = new FosterRecord();
        record.setUserId(userId);
        record.setStoreId(dto.getStoreId());
        record.setPetId(dto.getPetId());
        record.setCheckInDate(dto.getCheckInDate());
        record.setExpectedCheckOutDate(dto.getExpectedCheckOutDate());
        record.setDailyFee(dto.getDailyFee());
        record.setTotalFee(expectedFee);
        record.setStatus(FosterStatusEnum.PENDING_CHECKIN.getCode());
        fosterRecordMapper.insert(record);

        return convertToVO(record, store.getName(), null);
    }

    @Override
    public FosterRecordVO getById(Long userId, Long recordId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("寄养记录不存在");
        }
        StoreVO store = storeService.getById(record.getStoreId());
        return convertToVO(record, store != null ? store.getName() : null, null);
    }

    @Override
    @Transactional
    public FosterSettlementVO settleFoster(Long userId, Long recordId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("寄养记录不存在");
        }
        if (record.getStatus() != FosterStatusEnum.CHECKED_OUT.getCode()) {
            throw new BizException("当前状态不允许结算");
        }

        FosterSettlementVO vo = calculateSettlement(record);

        record.setActualCheckOutDate(LocalDate.now());
        record.setTotalFee(vo.getTotalFee());
        record.setStatus(FosterStatusEnum.PENDING_SETTLEMENT.getCode());
        fosterRecordMapper.updateById(record);

        eventPublisher.publishEvent(new FosterSettlementEvent(
                record.getId(), userId, vo.getTotalFee(), record.getOrderId()));

        return vo;
    }

    @Override
    public FosterSettlementVO previewSettlement(Long recordId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException("寄养记录不存在");
        }
        if (record.getStatus() != FosterStatusEnum.FOSTERING.getCode()
                && record.getStatus() != FosterStatusEnum.CHECKED_OUT.getCode()) {
            throw new BizException("当前状态不允许结算预览");
        }
        return calculateSettlement(record);
    }

    @Override
    @Transactional
    public FosterSettlementVO confirmSettlement(Long recordId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException("寄养记录不存在");
        }
        if (record.getStatus() != FosterStatusEnum.FOSTERING.getCode()
                && record.getStatus() != FosterStatusEnum.CHECKED_OUT.getCode()) {
            throw new BizException("当前状态不允许结算");
        }

        FosterSettlementVO settlement = calculateSettlement(record);

        // 创建寄养订单（type=3, status=10 待支付）
        Order order = new Order();
        order.setId(SnowflakeIdUtil.nextId());
        order.setOrderNo(SnowflakeIdUtil.nextIdStr());
        order.setUserId(record.getUserId());
        order.setType(OrderTypeEnum.FOSTER.getCode());
        order.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
        order.setTotalAmount(settlement.getTotalFee());
        order.setPayAmount(settlement.getTotalFee());
        order.setFreightAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setRemark("寄养费用 - " + settlement.getDays() + "天");
        orderMapper.insert(order);

        // 更新寄养记录
        record.setActualCheckOutDate(LocalDate.now());
        record.setTotalFee(settlement.getTotalFee());
        record.setStatus(FosterStatusEnum.PENDING_SETTLEMENT.getCode());
        record.setOrderId(order.getId());
        fosterRecordMapper.updateById(record);

        // 通知宠物主人
        notificationService.send(
                record.getUserId(),
                "寄养费用待支付",
                "您收到一笔寄养费用待支付，金额 ¥" + settlement.getTotalFee().toPlainString(),
                1
        );

        return settlement;
    }

    private FosterSettlementVO calculateSettlement(FosterRecord record) {
        LocalDate today = LocalDate.now();
        long expectedDays = ChronoUnit.DAYS.between(record.getCheckInDate(), record.getExpectedCheckOutDate());
        long actualDays = ChronoUnit.DAYS.between(record.getCheckInDate(), today);
        long overtimeDays = Math.max(0, actualDays - expectedDays);
        long normalDays = actualDays - overtimeDays;

        BigDecimal normalFee = record.getDailyFee().multiply(BigDecimal.valueOf(normalDays));
        BigDecimal overtimeFee = record.getDailyFee().multiply(BigDecimal.valueOf(overtimeDays)).multiply(OVERTIME_RATE);
        BigDecimal totalFee = normalFee.add(overtimeFee);

        FosterSettlementVO vo = new FosterSettlementVO();
        vo.setDailyFee(record.getDailyFee());
        vo.setDays((int) actualDays);
        vo.setNormalDays((int) normalDays);
        vo.setNormalFee(normalFee);
        vo.setOvertimeDays((int) overtimeDays);
        vo.setOvertimeFee(overtimeFee);
        vo.setTotalFee(totalFee);
        return vo;
    }

    @Override
    @Transactional
    public void cancel(Long userId, Long recordId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("寄养记录不存在");
        }
        // 状态机校验：10→99 或 20→99
        if (!FosterStatusEnum.canTransition(record.getStatus(), FosterStatusEnum.CANCELLED.getCode())) {
            throw new BizException("当前状态不允许取消");
        }
        record.setStatus(FosterStatusEnum.CANCELLED.getCode());
        fosterRecordMapper.updateById(record);
    }

    @Override
    @Transactional
    public void checkIn(Long userId, Long recordId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BizException("寄养记录不存在");
        }
        // 状态机校验：10→20（待入住→寄养中）
        if (!FosterStatusEnum.canTransition(record.getStatus(), FosterStatusEnum.FOSTERING.getCode())) {
            throw new BizException("当前状态不允许入住");
        }
        record.setStatus(FosterStatusEnum.FOSTERING.getCode());
        fosterRecordMapper.updateById(record);
    }

    @Override
    public List<FosterRecordVO> getMyRecords(Long userId) {
        List<FosterRecord> records = fosterRecordMapper.selectList(
                new LambdaQueryWrapper<FosterRecord>()
                        .eq(FosterRecord::getUserId, userId)
                        .orderByDesc(FosterRecord::getCreateTime)
        );
        return records.stream()
                .map(r -> {
                    StoreVO store = storeService.getById(r.getStoreId());
                    return convertToVO(r, store != null ? store.getName() : null, null);
                })
                .collect(Collectors.toList());
    }

    @Override
    public FosterDetailVO getDetailWithLogs(Long userId, Long recordId) {
        FosterRecord record = fosterRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BizException("寄养记录不存在");
        }
        // userId 为 null 时跳过校验（管理后台使用）
        if (userId != null && !record.getUserId().equals(userId)) {
            throw new BizException("寄养记录不存在");
        }
        StoreVO store = storeService.getById(record.getStoreId());

        // 查询日志时间轴（按 logDate 倒序）
        List<FosterLog> logs = fosterLogMapper.selectList(
                new LambdaQueryWrapper<FosterLog>()
                        .eq(FosterLog::getRecordId, recordId)
                        .orderByDesc(FosterLog::getLogDate)
        );

        FosterDetailVO vo = new FosterDetailVO();
        vo.setId(record.getId());
        vo.setOrderId(record.getOrderId());
        vo.setUserId(record.getUserId());
        vo.setStoreId(record.getStoreId());
        vo.setStoreName(store != null ? store.getName() : null);
        vo.setPetId(record.getPetId());
        vo.setCheckInDate(record.getCheckInDate());
        vo.setExpectedCheckOutDate(record.getExpectedCheckOutDate());
        vo.setActualCheckOutDate(record.getActualCheckOutDate());
        vo.setDailyFee(record.getDailyFee());
        long days = ChronoUnit.DAYS.between(record.getCheckInDate(), record.getExpectedCheckOutDate());
        vo.setExpectedFee(record.getDailyFee().multiply(BigDecimal.valueOf(days)));
        vo.setTotalFee(record.getTotalFee());
        vo.setStatus(record.getStatus());
        vo.setCreateTime(record.getCreateTime());
        vo.setLogs(logs.stream().map(this::convertLogToVO).collect(Collectors.toList()));
        return vo;
    }

    @Override
    public PageVO<FosterAdminVO> adminQuery(FosterQueryDTO dto) {
        LambdaQueryWrapper<FosterRecord> wrapper = new LambdaQueryWrapper<>();
        if (dto.getStoreId() != null) {
            wrapper.eq(FosterRecord::getStoreId, dto.getStoreId());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(FosterRecord::getStatus, dto.getStatus());
        }
        if (dto.getCheckInDateFrom() != null) {
            wrapper.ge(FosterRecord::getCheckInDate, dto.getCheckInDateFrom());
        }
        if (dto.getCheckInDateTo() != null) {
            wrapper.le(FosterRecord::getCheckInDate, dto.getCheckInDateTo());
        }
        wrapper.orderByDesc(FosterRecord::getCreateTime);

        Page<FosterRecord> page = new Page<>(dto.getPage(), dto.getSize());
        fosterRecordMapper.selectPage(page, wrapper);

        List<FosterAdminVO> records = page.getRecords().stream()
                .map(this::convertToAdminVO)
                .collect(Collectors.toList());
        return new PageVO<>(records, page.getTotal(), dto.getPage(), dto.getSize());
    }

    @Override
    public FosterReportVO getFosterReport() {
        FosterReportVO report = new FosterReportVO();

        Long fosteringCount = fosterRecordMapper.selectCount(
                new LambdaQueryWrapper<FosterRecord>()
                        .eq(FosterRecord::getStatus, FosterStatusEnum.FOSTERING.getCode()));
        report.setFosteringCount(fosteringCount.intValue());

        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);

        Long monthlyCheckin = fosterRecordMapper.selectCount(
                new LambdaQueryWrapper<FosterRecord>()
                        .ge(FosterRecord::getCheckInDate, monthStart));
        report.setMonthlyCheckinCount(monthlyCheckin.intValue());

        BigDecimal monthlyRevenue = fosterRecordMapper.sumMonthlyRevenue(monthStart);
        report.setMonthlyRevenue(monthlyRevenue);

        List<FosterReportVO.StoreReportItem> storeReports = fosterRecordMapper.selectStoreReport(monthStart);
        for (FosterReportVO.StoreReportItem item : storeReports) {
            StoreVO store = storeService.getById(item.getStoreId());
            item.setStoreName(store != null ? store.getName() : null);
        }
        report.setStoreReports(storeReports);

        return report;
    }

    private FosterRecordVO convertToVO(FosterRecord record, String storeName, String petName) {
        FosterRecordVO vo = new FosterRecordVO();
        vo.setId(record.getId());
        vo.setOrderId(record.getOrderId());
        vo.setUserId(record.getUserId());
        vo.setStoreId(record.getStoreId());
        vo.setStoreName(storeName);
        vo.setPetId(record.getPetId());
        vo.setPetName(petName);
        vo.setCheckInDate(record.getCheckInDate());
        vo.setExpectedCheckOutDate(record.getExpectedCheckOutDate());
        vo.setActualCheckOutDate(record.getActualCheckOutDate());
        vo.setDailyFee(record.getDailyFee());
        // 预计费用 = dailyFee × 天数
        long days = ChronoUnit.DAYS.between(record.getCheckInDate(), record.getExpectedCheckOutDate());
        vo.setExpectedFee(record.getDailyFee().multiply(BigDecimal.valueOf(days)));
        vo.setTotalFee(record.getTotalFee());
        vo.setStatus(record.getStatus());
        vo.setCreateTime(record.getCreateTime());
        return vo;
    }

    private FosterLogVO convertLogToVO(FosterLog log) {
        FosterLogVO vo = new FosterLogVO();
        vo.setId(log.getId());
        vo.setRecordId(log.getRecordId());
        vo.setFoodAmount(log.getFoodAmount());
        vo.setStoolStatus(log.getStoolStatus());
        vo.setSpiritStatus(log.getSpiritStatus());
        vo.setNote(log.getNote());
        vo.setVideoUrl(log.getVideoUrl());
        vo.setLogDate(log.getLogDate());
        vo.setCreateTime(log.getCreateTime());
        if (log.getPhotoUrls() != null) {
            try {
                vo.setPhotoUrls(objectMapper.readValue(log.getPhotoUrls(), new TypeReference<List<String>>() {}));
            } catch (Exception e) {
                vo.setPhotoUrls(Collections.emptyList());
            }
        }
        return vo;
    }

    private FosterAdminVO convertToAdminVO(FosterRecord record) {
        FosterAdminVO vo = new FosterAdminVO();
        vo.setId(record.getId());
        vo.setUserId(record.getUserId());
        vo.setStoreId(record.getStoreId());
        vo.setStoreName(storeService.getNameById(record.getStoreId()));
        vo.setPetId(record.getPetId());
        vo.setPetName(petService.getNameById(record.getPetId()));
        vo.setCheckInDate(record.getCheckInDate());
        vo.setExpectedCheckOutDate(record.getExpectedCheckOutDate());
        vo.setActualCheckOutDate(record.getActualCheckOutDate());
        vo.setDailyFee(record.getDailyFee());
        vo.setTotalFee(record.getTotalFee());
        vo.setStatus(record.getStatus());
        vo.setCreateTime(record.getCreateTime());
        Long logCount = fosterLogMapper.selectCount(
                new LambdaQueryWrapper<FosterLog>().eq(FosterLog::getRecordId, record.getId()));
        vo.setLogCount(logCount.intValue());
        return vo;
    }
}
