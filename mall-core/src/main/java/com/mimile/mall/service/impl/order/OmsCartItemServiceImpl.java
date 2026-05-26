package com.mimile.mall.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.order.OmsCartItem;
import com.mimile.mall.mapper.order.OmsCartItemMapper;
import com.mimile.mall.service.order.OmsCartItemService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OmsCartItemServiceImpl extends ServiceImpl<OmsCartItemMapper, OmsCartItem> implements OmsCartItemService {

    @Override
    public OmsCartItem add(OmsCartItem cartItem, Long memberId) {
        cartItem.setMemberId(memberId);
        
        // 检查购物车中是否已经有该商品（这里简单起见，按 productId 判断，实际可能还需要判断 skuId）
        LambdaQueryWrapper<OmsCartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsCartItem::getMemberId, memberId)
               .eq(OmsCartItem::getProductId, cartItem.getProductId())
               .eq(OmsCartItem::getDeleteStatus, 0);
               
        if (cartItem.getProductSkuId() != null) {
            wrapper.eq(OmsCartItem::getProductSkuId, cartItem.getProductSkuId());
        }

        OmsCartItem existCartItem = this.getOne(wrapper);
        if (existCartItem != null) {
            // 如果存在，则只增加数量
            existCartItem.setModifyDate(LocalDateTime.now());
            existCartItem.setQuantity(existCartItem.getQuantity() + cartItem.getQuantity());
            this.updateById(existCartItem);
            return existCartItem;
        } else {
            // 如果不存在，则新增
            cartItem.setCreateDate(LocalDateTime.now());
            cartItem.setDeleteStatus(0);
            this.save(cartItem);
            return cartItem;
        }
    }

    @Override
    public List<OmsCartItem> list(Long memberId) {
        LambdaQueryWrapper<OmsCartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsCartItem::getMemberId, memberId)
               .eq(OmsCartItem::getDeleteStatus, 0)
               .orderByDesc(OmsCartItem::getCreateDate);
        return this.list(wrapper);
    }

    @Override
    public boolean updateQuantity(Long id, Long memberId, Integer quantity) {
        OmsCartItem cartItem = this.getOne(new LambdaQueryWrapper<OmsCartItem>()
                .eq(OmsCartItem::getId, id)
                .eq(OmsCartItem::getMemberId, memberId)
                .eq(OmsCartItem::getDeleteStatus, 0));
        
        if (cartItem != null) {
            cartItem.setQuantity(quantity);
            cartItem.setModifyDate(LocalDateTime.now());
            return this.updateById(cartItem);
        }
        return false;
    }

    @Override
    public int delete(List<Long> ids, Long memberId) {
        LambdaQueryWrapper<OmsCartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsCartItem::getMemberId, memberId)
               .in(OmsCartItem::getId, ids);
        // 软删除
        OmsCartItem updateObj = new OmsCartItem();
        updateObj.setDeleteStatus(1);
        updateObj.setModifyDate(LocalDateTime.now());
        
        this.update(updateObj, wrapper);
        return ids.size(); // 返回影响的条数（简化处理）
    }

    @Override
    public int clear(Long memberId) {
        LambdaQueryWrapper<OmsCartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsCartItem::getMemberId, memberId)
               .eq(OmsCartItem::getDeleteStatus, 0);
               
        OmsCartItem updateObj = new OmsCartItem();
        updateObj.setDeleteStatus(1);
        updateObj.setModifyDate(LocalDateTime.now());
        
        boolean success = this.update(updateObj, wrapper);
        return success ? 1 : 0;
    }
}
