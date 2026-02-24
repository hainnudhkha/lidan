package com.lidan.module.biz.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("biz_record")
public class Record {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long ledgerId;
    private String guestName;
    private BigDecimal amount;
    private String remark; // 微信/现金/代礼
    private LocalDateTime createTime;
}
