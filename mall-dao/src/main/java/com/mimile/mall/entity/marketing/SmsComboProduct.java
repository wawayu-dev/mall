package com.mimile.mall.entity.marketing;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sms_combo_product")
public class SmsComboProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private Long mainProductId;
    
    private String subProductIds;
    
    private BigDecimal comboPrice;
    
    /**
     * 0: 下线 1: 上线
     */
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
