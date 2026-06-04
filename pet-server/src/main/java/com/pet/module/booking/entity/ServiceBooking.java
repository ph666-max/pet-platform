package com.pet.module.booking.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("service_bookings")
@Data
public class ServiceBooking {

    private Long id;

    private Long orderId;

    private Long userId;

    private Long storeId;

    private Long petId;

    private Long employeeId;

    @TableField("service_type")
    private String serviceType;

    private LocalDate bookingDate;

    @TableField("booking_time_start")
    private String timeStart;

    @TableField("booking_time_end")
    private String timeEnd;

    private Integer status;

    private String verifyCode;

    private LocalDateTime checkinTime;

    private LocalDateTime completeTime;

    private String completionPhotos;

    private String completionNote;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
