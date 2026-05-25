package com.mimile.mall.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.product.PmsProduct;

public interface PmsProductService extends IService<PmsProduct> {
    
    /**
     * 综合搜索商品
     */
    CommonPage<PmsProduct> search(String keyword, Long categoryId, Integer sort, Integer pageNum, Integer pageSize);
    
    /**
     * 获取最新商品
     */
    CommonPage<PmsProduct> listNew(Integer pageNum, Integer pageSize);
    
    /**
     * 获取特卖商品 (特价专区)
     */
    CommonPage<PmsProduct> listPromotion(Integer pageNum, Integer pageSize);
    
    /**
     * 获取热卖商品 (按销量排序)
     */
    CommonPage<PmsProduct> listHot(Integer pageNum, Integer pageSize);

    /**
     * 获取商品详情
     */
    PmsProduct getProductDetail(Long id);
}
