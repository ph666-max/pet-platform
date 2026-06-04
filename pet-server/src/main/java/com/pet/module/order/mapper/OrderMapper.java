package com.pet.module.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.module.order.entity.Order;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM orders WHERE create_time >= #{start} AND create_time <= #{end} AND status NOT IN (0, 5)")
    BigDecimal sumPayAmountByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
