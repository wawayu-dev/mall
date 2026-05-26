package com.mimile.mall.entity.marketing;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sms_flash_promotion")
public class SmsFlashPromotion {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private Long productId;
    
    private BigDecimal flashPrice;
    
    private Integer stock;
    
    /**
     * 0: 未开始 1: 进行中 2: 已结束
     */
    private Integer status;
    
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
