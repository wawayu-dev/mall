package com.mimile.mall.entity.marketing;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sms_points_mall_product")
public class SmsPointsMallProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 类型：0->实物商品；1->优惠券
     */
    private Integer type;
    
    /**
     * 商品ID 或 优惠券ID
     */
    private Long itemId;
    
    /**
     * 需要兑换的积分
     */
    private Integer pointsRequired;
    
    /**
     * 兑换库存
     */
    private Integer stock;
    
    /**
     * 状态：0->下线；1->上线
     */
    private Integer status;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
    
    @TableField(exist = false)
    private String itemName;
    
    @TableField(exist = false)
    private String itemPic;
}
