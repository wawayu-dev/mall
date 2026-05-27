package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.marketing.SmsPointsMallProduct;
import com.mimile.mall.entity.member.UmsMember;

public interface SmsPointsMallProductService extends IService<SmsPointsMallProduct> {
    
    /**
     * 分页获取积分商城商品列表
     */
    CommonPage<SmsPointsMallProduct> listProducts(Integer type, Integer pageNum, Integer pageSize);
    
    /**
     * 积分兑换商品/优惠券
     * @param mallProductId 积分商城商品ID
     * @param member 当前会员
     */
    void exchange(Long mallProductId, UmsMember member);
}
