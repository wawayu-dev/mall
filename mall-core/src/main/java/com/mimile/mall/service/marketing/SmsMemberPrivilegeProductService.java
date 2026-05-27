package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.marketing.SmsMemberPrivilegeProduct;

public interface SmsMemberPrivilegeProductService extends IService<SmsMemberPrivilegeProduct> {
    
    /**
     * 获取当前会员可购买的特权商品列表
     * @param memberLevelId 当前会员等级ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     */
    CommonPage<SmsMemberPrivilegeProduct> listPrivilegeProducts(Long memberLevelId, Integer pageNum, Integer pageSize);
}
