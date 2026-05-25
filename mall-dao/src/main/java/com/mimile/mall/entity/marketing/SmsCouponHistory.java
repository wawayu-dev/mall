package com.mimile.mall.entity.marketing;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sms_coupon_history")
public class SmsCouponHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long couponId;
    
    private Long memberId;
    
    private String couponCode;
    
    /**
     * 领取人昵称
     */
    private String memberNickname;
    
    /**
     * 获取类型：0->后台赠送；1->主动获取
     */
    private Integer getType;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    
    /**
     * 使用状态：0->未使用；1->已使用；2->已过期
     */
    private Integer useStatus;
    
    /**
     * 使用时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime useTime;
    
    /**
     * 订单号码
     */
    private Long orderId;
    
    /**
     * 订单号码
     */
    private String orderSn;

    // ----- 冗余的优惠券详细信息，供前端展示使用 -----
    @TableField(exist = false)
    private java.math.BigDecimal amount;

    @TableField(exist = false)
    private java.math.BigDecimal minPoint;

    @TableField(exist = false)
    private String name;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
}