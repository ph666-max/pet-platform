package com.pet.module.booking.service;

import com.pet.module.booking.vo.BookingVO;

import java.time.LocalDate;
import java.util.List;

public interface BookingCheckinService {

    /**
     * 核销预约（状态 20→30）
     */
    void checkin(Long bookingId);

    /**
     * 查询门店今日预约（员工看板）
     */
    List<BookingVO> getTodayBookings(Long storeId);

    /**
     * 查询门店预约列表（支持日期+状态筛选）
     */
    List<BookingVO> getBookingsByStore(Long storeId, LocalDate date, Integer status);
}
