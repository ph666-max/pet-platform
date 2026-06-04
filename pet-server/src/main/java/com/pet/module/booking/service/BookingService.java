package com.pet.module.booking.service;

import com.pet.module.booking.dto.BookingCreateDTO;
import com.pet.module.booking.dto.BookingRescheduleDTO;
import com.pet.module.booking.dto.ServiceCompleteDTO;
import com.pet.module.booking.vo.BookingVO;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {

    BookingVO createBooking(Long userId, BookingCreateDTO dto);

    BookingVO getById(Long userId, Long bookingId);

    List<BookingVO> getList(Long userId);

    void completeService(Long bookingId, ServiceCompleteDTO dto);

    void cancel(Long userId, Long bookingId);

    void reschedule(Long userId, Long bookingId, BookingRescheduleDTO dto);

    /** 统计指定日期的预约数（管理后台） */
    Long countByDate(LocalDate date);

    /** 统计指定门店的预约数（管理后台/数据权限） */
    Long countByStoreId(Long storeId);

    /** 查询指定门店的预约列表（管理后台/数据权限） */
    List<BookingVO> getByStoreId(Long storeId);

    /** 查询可预约时段（Redis 扫描） */
    List<java.util.Map<String, Object>> getAvailableSlots(Long storeId, LocalDate date);
}
