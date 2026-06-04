package com.pet.module.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pet.module.notification.entity.Notification;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface NotificationMapper extends BaseMapper<Notification> {

    @Update("UPDATE notifications SET read_status = 1 WHERE user_id = #{userId} AND read_status = 0 AND is_deleted = 0")
    void markAllAsRead(@Param("userId") Long userId);
}
