package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.SmsCoupon;
import com.mimile.mall.entity.SmsCouponHistory;
import com.mimile.mall.service.SmsCouponHistoryService;
import com.mimile.mall.service.SmsCouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/coupon")
@Tag(name = "SmsCouponController", description = "会员优惠券管理")
@RequiredArgsConstructor
public class SmsCouponController {

    private final SmsCouponService couponService;
    private final SmsCouponHistoryService couponHistoryService;

    @Operation(summary = "领取优惠券")
    @PostMapping("/add/{couponId}")
    public CommonResult<Boolean> add(@PathVariable("couponId") Long couponId) {
        // TODO: 检查优惠券状态并领取
        SmsCouponHistory history = new SmsCouponHistory();
        history.setCouponId(couponId);
        return CommonResult.success(couponHistoryService.save(history));
    }

    @Operation(summary = "获取当前用户的优惠券列表")
    @GetMapping("/list")
    public CommonResult<List<SmsCouponHistory>> list(@RequestParam(value = "useStatus", required = false) Integer useStatus) {
        // TODO: 根据当前登录用户ID及状态查询
        return CommonResult.success(couponHistoryService.list());
    }
}