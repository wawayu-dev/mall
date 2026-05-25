package com.mimile.mall.entity.product;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
@Data
@TableName("pms_product_category")
public class PmsProductCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long parentId;
    private String name;
    private Integer level;
    private Integer sort;
    private String icon;
    private Integer showStatus;
}