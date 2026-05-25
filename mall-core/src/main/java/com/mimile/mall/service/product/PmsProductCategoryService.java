package com.mimile.mall.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.product.PmsProductCategory;

import java.util.List;
import java.util.Map;

public interface PmsProductCategoryService extends IService<PmsProductCategory> {
    /**
     * 以树形结构获取所有商品分类
     */
    List<Map<String, Object>> listWithTree();
}
