package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.marketing.SmsPointsMallProduct;
import com.mimile.mall.entity.marketing.SmsCoupon;
import com.mimile.mall.entity.member.UmsIntegrationChangeHistory;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.mapper.marketing.SmsCouponMapper;
import com.mimile.mall.mapper.marketing.SmsPointsMallProductMapper;
import com.mimile.mall.mapper.product.PmsProductMapper;
import com.mimile.mall.service.marketing.SmsCouponService;
import com.mimile.mall.service.marketing.SmsPointsMallProductService;
import com.mimile.mall.service.member.UmsIntegrationChangeHistoryService;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.order.OmsOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SmsPointsMallProductServiceImpl extends ServiceImpl<SmsPointsMallProductMapper, SmsPointsMallProduct> implements SmsPointsMallProductService {

    @Autowired
    private UmsMemberService memberService;
    
    @Autowired
    private UmsIntegrationChangeHistoryService integrationService;
    
    @Autowired
    private SmsCouponService couponService;
    
    @Autowired
    private OmsOrderService orderService;
    
    @Autowired
    private PmsProductMapper productMapper;
    
    @Autowired
    private SmsCouponMapper couponMapper;

    private <T> CommonPage<T> restPage(com.baomidou.mybatisplus.core.metadata.IPage<T> pageInfo) {
        CommonPage<T> result = new CommonPage<T>();
        result.setTotalPage((int) pageInfo.getPages());
        result.setPageNum((int) pageInfo.getCurrent());
        result.setPageSize((int) pageInfo.getSize());
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getRecords());
        return result;
    }

    @Override
    public CommonPage<SmsPointsMallProduct> listProducts(Integer type, Integer pageNum, Integer pageSize) {
        Page<SmsPointsMallProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsPointsMallProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsPointsMallProduct::getStatus, 1);
        if (type != null) {
            wrapper.eq(SmsPointsMallProduct::getType, type);
        }
        Page<SmsPointsMallProduct> resultPage = this.page(page, wrapper);
        if (resultPage.getRecords() != null) {
            for (SmsPointsMallProduct record : resultPage.getRecords()) {
                if (record.getType() == 0) { // 实物商品
                    PmsProduct product = productMapper.selectById(record.getItemId());
                    if (product != null) {
                        record.setItemName(product.getName());
                        record.setItemPic(product.getPic());
                    }
                } else if (record.getType() == 1) { // 优惠券
                    SmsCoupon coupon = couponMapper.selectById(record.getItemId());
                    if (coupon != null) {
                        record.setItemName(coupon.getName());
                        record.setItemPic("https://img.alicdn.com/tfs/TB1.s0BvVYqK1RjSZLeXXbXppXa-120-120.png"); // 给个默认优惠券图标
                    }
                }
            }
        }
        return restPage(resultPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchange(Long mallProductId, UmsMember member) {
        SmsPointsMallProduct mallProduct = this.getById(mallProductId);
        if (mallProduct == null || mallProduct.getStatus() != 1) {
            throw new RuntimeException("兑换商品不存在或已下线");
        }
        if (mallProduct.getStock() <= 0) {
            throw new RuntimeException("兑换商品库存不足");
        }
        
        // 检查积分
        Integer pointsRequired = mallProduct.getPointsRequired();
        if (member.getIntegration() == null || member.getIntegration() < pointsRequired) {
            throw new RuntimeException("积分不足，无法兑换");
        }
        
        // 扣减库存
        mallProduct.setStock(mallProduct.getStock() - 1);
        this.updateById(mallProduct);
        
        // 扣减积分
        UmsMember updateMember = new UmsMember();
        updateMember.setId(member.getId());
        updateMember.setIntegration(member.getIntegration() - pointsRequired);
        memberService.updateById(updateMember);
        
        // 记录积分历史
        UmsIntegrationChangeHistory history = new UmsIntegrationChangeHistory();
        history.setMemberId(member.getId());
        history.setCreateTime(LocalDateTime.now());
        history.setChangeType(1); // 减少
        history.setChangeCount(pointsRequired);
        history.setOperateMan(member.getUsername());
        history.setOperateNote("积分商城兑换");
        history.setSourceType(0); 
        integrationService.save(history);
        
        // 发放兑换物
        if (mallProduct.getType() == 1) {
            // 兑换优惠券
            couponService.add(mallProduct.getItemId(), member.getId(), member.getNickname());
        } else if (mallProduct.getType() == 0) {
            // 兑换实物商品
            // 简化处理，直接可以生成一个0元订单或由用户后续去下单，这里假设兑换后生成一条记录即可
            // 实际可能需要生成 OmsOrder，状态为待发货
        }
    }
}
