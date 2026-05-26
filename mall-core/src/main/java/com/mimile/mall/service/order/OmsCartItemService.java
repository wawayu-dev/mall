package com.mimile.mall.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.order.OmsCartItem;

import java.util.List;

public interface OmsCartItemService extends IService<OmsCartItem> {
    
    /**
     * 添加商品到购物车
     * @param cartItem 购物车项信息
     * @param memberId 当前会员ID
     * @return 添加成功后的购物车项
     */
    OmsCartItem add(OmsCartItem cartItem, Long memberId);
    
    /**
     * 获取当前会员的购物车列表
     * @param memberId 当前会员ID
     * @return 购物车列表
     */
    List<OmsCartItem> list(Long memberId);
    
    /**
     * 修改购物车中某个商品的数量
     * @param id 购物车项ID
     * @param memberId 当前会员ID
     * @param quantity 数量
     * @return 是否成功
     */
    boolean updateQuantity(Long id, Long memberId, Integer quantity);
    
    /**
     * 删除购物车中的某个商品
     * @param ids 购物车项ID列表
     * @param memberId 当前会员ID
     * @return 成功删除的数量
     */
    int delete(List<Long> ids, Long memberId);
    
    /**
     * 清空当前会员的购物车
     * @param memberId 当前会员ID
     * @return 成功删除的数量
     */
    int clear(Long memberId);
}
