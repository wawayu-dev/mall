package com.mimile.mall.entity.member;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ums_member_balance_log")
public class UmsMemberBalanceLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    
    /**
     * 金额变化（正数增加，负数减少）
     */
    private BigDecimal amount;
    
    /**
     * 类型：1->充值；2->消费；3->退款
     */
    private Integer type;
    
    /**
     * 备注
     */
    private String note;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}