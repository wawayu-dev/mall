package com.mimile.mall.entity.product;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@TableName("pms_product")
public class PmsProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private Long shopId;
    private String name;
    private String pic;
    private String productSn;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sale;
    private Integer publishStatus;
    private Integer newStatus;
    private Integer recommandStatus;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}