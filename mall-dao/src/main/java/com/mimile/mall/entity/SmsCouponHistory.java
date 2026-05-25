package com.mimile.mall.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data
@TableName("sms_coupon_history")
public class SmsCouponHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long couponId;
    private Long memberId;
    private Integer useStatus;
    private LocalDateTime useTime;
    private Long orderId;
    private LocalDateTime createTime;
}