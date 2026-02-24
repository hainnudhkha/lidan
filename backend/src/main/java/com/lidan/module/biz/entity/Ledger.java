package com.lidan.module.biz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("biz_ledger")
public class Ledger {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private LocalDate eventDate;
    private String type; // 婚礼、白事、满月、乔迁、其他
    private BigDecimal totalAmount;
    private Integer totalCount;
    private String status; // 0-进行中 1-已归档
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
