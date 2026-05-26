package com.mimile.mall.entity.order;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("oms_cart_item")
public class OmsCartItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 会员id
     */
    private Long memberId;
    
    /**
     * 商品id
     */
    private Long productId;
    
    /**
     * 商品sku id
     */
    private Long productSkuId;
    
    /**
     * 购买数量
     */
    private Integer quantity;
    
    /**
     * 添加到购物车的价格
     */
    private BigDecimal price;
    
    /**
     * 商品主图
     */
    private String productPic;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品副标题（卖点）
     */
    private String productSubTitle;
    
    /**
     * 商品sku条码
     */
    private String productSkuCode;
    
    /**
     * 会员昵称
     */
    private String memberNickname;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createDate;
    
    /**
     * 修改时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime modifyDate;
    
    /**
     * 是否删除
     */
    private Integer deleteStatus;
    
    /**
     * 商品分类
     */
    private Long productCategoryId;
    
    private String productBrand;
    private String productSn;
    
    /**
     * 商品销售属性:[{"key":"颜色","value":"颜色"},{"key":"容量","value":"4G"}]
     */
    private String productAttr;
}
