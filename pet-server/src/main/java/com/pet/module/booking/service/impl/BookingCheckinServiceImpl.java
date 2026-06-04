package com.pet.module.booking.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pet.common.exception.BizException;
import com.pet.common.exception.ErrorCode;
import com.pet.module.booking.entity.ServiceBooking;
import com.pet.module.booking.enums.BookingStatusEnum;
import com.pet.module.booking.mapper.ServiceBookingMapper;
import com.pet.module.booking.service.BookingCheckinService;
import com.pet.module.booking.vo.BookingVO;
import com.pet.module.store.service.StoreService;
import com.pet.module.pet.service.PetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingCheckinServiceImpl implements BookingCheckinService {

    private final ServiceBookingMapper bookingMapper;
    private final StoreService storeService;
    private final PetService petService;

    @Override
    @Transactional
    public void checkin(Long bookingId) {
        ServiceBooking booking = bookingMapper.selectById(bookingId);
        if (booking == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        // 状态校验：必须为 0（待确认）或 1（已确认）
        int current = booking.getStatus();
        if (current != BookingStatusEnum.PENDING_CONFIRM.getCode()
                && current != BookingStatusEnum.CONFIRMED.getCode()) {
            throw new BizException(ErrorCode.BAD_REQUEST.getCode(), "当前预约状态不可核销");
        }
        // 状态流转：0→2 或 1→2（一步到位到服务中）
        booking.setStatus(BookingStatusEnum.IN_SERVICE.getCode());
        booking.setCheckinTime(LocalDateTime.now());
        bookingMapper.updateById(booking);
    }

    @Override
    public List<BookingVO> getTodayBookings(Long storeId) {
        LocalDate today = LocalDate.now();
        List<ServiceBooking> bookings = bookingMapper.selectList(
                new LambdaQueryWrapper<ServiceBooking>()
                        .eq(ServiceBooking::getStoreId, storeId)
                        .eq(ServiceBooking::getBookingDate, today)
                        .orderByAsc(ServiceBooking::getTimeStart)
        );
        return bookings.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<BookingVO> getBookingsByStore(Long storeId, LocalDate date, Integer status) {
        LambdaQueryWrapper<ServiceBooking> qw = new LambdaQueryWrapper<ServiceBooking>()
                .eq(ServiceBooking::getStoreId, storeId);
        if (date != null) {
            qw.eq(ServiceBooking::getBookingDate, date);
        }
        if (status != null) {
            qw.eq(ServiceBooking::getStatus, status);
        }
        qw.orderByDesc(ServiceBooking::getCreateTime);
        List<ServiceBooking> bookings = bookingMapper.selectList(qw);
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

        vo.setStoreName(storeService.getNameById(booking.getStoreId()));
        vo.setPetName(petService.getNameById(booking.getPetId()));
        return vo;
    }
}
