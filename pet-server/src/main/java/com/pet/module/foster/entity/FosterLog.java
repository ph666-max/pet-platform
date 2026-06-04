package com.pet.module.foster.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("foster_logs")
@Data
public class FosterLog {

    private Long id;

    @TableField("foster_id")
    private Long recordId;

    private Long employeeId;

    /** 饮食量(如:正常/偏少/偏多) */
    private String foodAmount;

    /** 排便情况(如:正常/偏软/腹泻) */
    private String stoolStatus;

    /** 精神状态(如:活泼/一般/萎靡) */
    private String spiritStatus;

    /** 备注/内容 */
    @TableField("content")
    private String note;

    /** 照片URL列表JSON */
    @TableField("images")
    private String photoUrls;

    private String videoUrl;

    private LocalDate logDate;

    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    @TableField(exist = false)
    private LocalDateTime updateTime;
}
