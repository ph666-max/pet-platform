package com.pet.module.dashboard.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ReportRowVO implements Serializable {

    @ExcelProperty(value = "订单号", index = 0)
    @ColumnWidth(20)
    private String orderNo;

    @ExcelProperty(value = "金额", index = 1)
    @ColumnWidth(15)
    private BigDecimal amount;

    @ExcelProperty(value = "状态", index = 2)
    @ColumnWidth(12)
    private String statusDesc;

    @ExcelProperty(value = "创建时间", index = 3)
    @ColumnWidth(22)
    private String createTime;

    @ExcelProperty(value = "配送日期", index = 4)
    @ColumnWidth(15)
    private String deliveryDate;

    @ExcelProperty(value = "日期", index = 5)
    @ColumnWidth(15)
    private String dateStr;

    @ExcelProperty(value = "零售额", index = 6)
    @ColumnWidth(15)
    private BigDecimal retailAmount;

    @ExcelProperty(value = "服务额", index = 7)
    @ColumnWidth(15)
    private BigDecimal serviceAmount;

    @ExcelProperty(value = "寄养额", index = 8)
    @ColumnWidth(15)
    private BigDecimal fosterAmount;

    @ExcelProperty(value = "总营收", index = 9)
    @ColumnWidth(15)
    private BigDecimal totalAmount;

    @ExcelProperty(value = "预约号", index = 10)
    @ColumnWidth(20)
    private String bookingId;

    @ExcelProperty(value = "服务类型", index = 11)
    @ColumnWidth(12)
    private String serviceType;

    @ExcelProperty(value = "门店", index = 12)
    @ColumnWidth(20)
    private String storeName;

    @ExcelProperty(value = "预约日期", index = 13)
    @ColumnWidth(15)
    private String bookingDate;

    @ExcelProperty(value = "员工", index = 14)
    @ColumnWidth(15)
    private String employeeName;

    @ExcelProperty(value = "服务完成数", index = 15)
    @ColumnWidth(15)
    private Integer serviceCount;

    @ExcelProperty(value = "寄养管理数", index = 16)
    @ColumnWidth(15)
    private Integer fosterCount;
}
