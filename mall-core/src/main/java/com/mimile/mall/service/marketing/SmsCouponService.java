package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.marketing.SmsCoupon;
import com.mimile.mall.entity.marketing.SmsCouponHistory;

import java.util.List;

public interface SmsCouponService extends IService<SmsCoupon> {
    
    /**
     * 会员领取优惠券
     * @param couponId 优惠券id
     * @param memberId 会员id
     * @param memberNickname 会员昵称
     */
    void add(Long couponId, Long memberId, String memberNickname);

    /**
     * 获取会员优惠券历史列表
     * @param memberId 会员id
     * @param useStatus 使用状态
     */
    List<SmsCouponHistory> listHistory(Long memberId, Integer useStatus);
}