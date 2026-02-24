package com.lidan.module.biz.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExportRecordVO {
    @ExcelProperty("宾客姓名")
    @ColumnWidth(20)
    private String guestName;

    @ExcelProperty("礼金金额")
    @ColumnWidth(15)
    private BigDecimal amount;

    @ExcelProperty("备注")
    @ColumnWidth(25)
    private String remark;

    @ExcelProperty("记账时间")
    @ColumnWidth(25)
    private LocalDateTime createTime;
}
