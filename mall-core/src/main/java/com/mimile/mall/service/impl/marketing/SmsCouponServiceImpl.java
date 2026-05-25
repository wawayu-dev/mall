package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.common.exception.Asserts;
import com.mimile.mall.entity.marketing.SmsCoupon;
import com.mimile.mall.entity.marketing.SmsCouponHistory;
import com.mimile.mall.mapper.marketing.SmsCouponMapper;
import com.mimile.mall.service.marketing.SmsCouponHistoryService;
import com.mimile.mall.service.marketing.SmsCouponService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SmsCouponServiceImpl extends ServiceImpl<SmsCouponMapper, SmsCoupon> implements SmsCouponService {

    private final SmsCouponHistoryService couponHistoryService;

    public SmsCouponServiceImpl(SmsCouponHistoryService couponHistoryService) {
        this.couponHistoryService = couponHistoryService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Long couponId, Long memberId, String memberNickname) {
        // 获取优惠券信息
        SmsCoupon coupon = this.getById(couponId);
        if (coupon == null) {
            Asserts.fail("优惠券不存在");
        }
        if (coupon.getCount() != null && coupon.getCount() <= 0) {
            Asserts.fail("优惠券已经领完了");
        }
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getEnableTime() != null && now.isBefore(coupon.getEnableTime())) {
            Asserts.fail("优惠券还没到领取时间");
        }
        // 判断用户领取的数量是否超过限制
        long count = couponHistoryService.count(new LambdaQueryWrapper<SmsCouponHistory>()
                .eq(SmsCouponHistory::getCouponId, couponId)
                .eq(SmsCouponHistory::getMemberId, memberId));
        if (coupon.getPerLimit() != null && count >= coupon.getPerLimit()) {
            Asserts.fail("您已经领取过该优惠券");
        }
        
        // 生成领取历史
        SmsCouponHistory couponHistory = new SmsCouponHistory();
        couponHistory.setCouponId(couponId);
        couponHistory.setCouponCode(UUID.randomUUID().toString().substring(0, 8)); // 模拟生成8位优惠码
        couponHistory.setCreateTime(now);
        couponHistory.setMemberId(memberId);
        couponHistory.setMemberNickname(memberNickname);
        couponHistory.setGetType(1); // 主动获取
        couponHistory.setUseStatus(0); // 未使用
        couponHistoryService.save(couponHistory);
        
        // 修改优惠券表的数量、领取数量
        if (coupon.getCount() != null && coupon.getCount() > 0) {
            coupon.setCount(coupon.getCount() - 1);
        }
        coupon.setReceiveCount(coupon.getReceiveCount() == null ? 1 : coupon.getReceiveCount() + 1);
        this.updateById(coupon);
    }

    @Override
    public List<SmsCouponHistory> listHistory(Long memberId, Integer useStatus) {
        LambdaQueryWrapper<SmsCouponHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsCouponHistory::getMemberId, memberId);
        if (useStatus != null) {
            wrapper.eq(SmsCouponHistory::getUseStatus, useStatus);
        }
        wrapper.orderByDesc(SmsCouponHistory::getCreateTime);
        List<SmsCouponHistory> historyList = couponHistoryService.list(wrapper);
        for (SmsCouponHistory history : historyList) {
            SmsCoupon coupon = this.getById(history.getCouponId());
            if (coupon != null) {
                history.setName(coupon.getName());
                history.setAmount(coupon.getAmount());
                history.setMinPoint(coupon.getMinPoint());
                history.setEndTime(coupon.getEndTime());
            }
        }
        return historyList;
    }
}