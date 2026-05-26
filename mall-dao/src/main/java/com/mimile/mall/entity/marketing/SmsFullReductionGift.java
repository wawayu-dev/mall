package com.mimile.mall.entity.marketing;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sms_full_reduction_gift")
public class SmsFullReductionGift {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private BigDecimal fullAmount;
    
    /**
     * 0: 送优惠券 1: 送现金 2: 送礼品
     */
    private Integer giftType;
    
    private String giftValue;
    
    /**
     * 0: 未开始 1: 进行中 2: 已结束
     */
    private Integer status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
