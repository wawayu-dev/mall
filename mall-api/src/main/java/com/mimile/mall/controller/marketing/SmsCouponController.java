package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsCouponHistory;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsCouponService;
import com.mimile.mall.service.member.UmsMemberService;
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
    private final UmsMemberService memberService;

    @Operation(summary = "领取指定优惠券")
    @PostMapping("/add/{couponId}")
    public CommonResult<Boolean> add(@PathVariable("couponId") Long couponId, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        couponService.add(couponId, member.getId(), member.getNickname());
        return CommonResult.success(true, "领取成功");
    }

    @Operation(summary = "获取会员优惠券历史列表")
    @GetMapping("/list")
    public CommonResult<List<SmsCouponHistory>> list(@RequestParam(value = "useStatus", required = false) Integer useStatus, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        List<SmsCouponHistory> couponHistoryList = couponService.listHistory(member.getId(), useStatus);
        return CommonResult.success(couponHistoryList);
    }
}