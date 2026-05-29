package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsCoupon;
import com.mimile.mall.entity.member.UmsGiftCard;
import com.mimile.mall.service.marketing.SmsCouponService;
import com.mimile.mall.service.member.UmsGiftCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/asset")
@Tag(name = "AdminAssetController", description = "后台-资产管理(优惠券、礼品卡)")
@RequiredArgsConstructor
public class AdminAssetController {

    private final SmsCouponService couponService;
    private final UmsGiftCardService giftCardService;

    @Operation(summary = "分页获取优惠券列表")
    @GetMapping("/coupon/list")
    public CommonResult<CommonPage<SmsCoupon>> listCoupons(@RequestParam(value = "name", required = false) String name,
                                                           @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                           @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<SmsCoupon> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsCoupon> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(SmsCoupon::getName, name);
        }
        wrapper.orderByDesc(SmsCoupon::getId);
        Page<SmsCoupon> couponPage = couponService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(couponPage.getRecords(), couponPage.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "添加优惠券")
    @PostMapping("/coupon/create")
    public CommonResult<?> createCoupon(@RequestBody SmsCoupon coupon) {
        coupon.setUseCount(0);
        coupon.setReceiveCount(0);
        boolean success = couponService.save(coupon);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "修改优惠券")
    @PostMapping("/coupon/update/{id}")
    public CommonResult<?> updateCoupon(@PathVariable("id") Long id, @RequestBody SmsCoupon coupon) {
        coupon.setId(id);
        boolean success = couponService.updateById(coupon);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "删除优惠券")
    @PostMapping("/coupon/delete/{id}")
    public CommonResult<?> deleteCoupon(@PathVariable("id") Long id) {
        boolean success = couponService.removeById(id);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "分页获取礼品卡列表")
    @GetMapping("/giftCard/list")
    public CommonResult<CommonPage<UmsGiftCard>> listGiftCards(@RequestParam(value = "cardNo", required = false) String cardNo,
                                                               @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                               @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<UmsGiftCard> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsGiftCard> wrapper = new LambdaQueryWrapper<>();
        if (cardNo != null && !cardNo.isEmpty()) {
            wrapper.like(UmsGiftCard::getCardNo, cardNo);
        }
        wrapper.orderByDesc(UmsGiftCard::getId);
        Page<UmsGiftCard> cardPage = giftCardService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(cardPage.getRecords(), cardPage.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "生成礼品卡")
    @PostMapping("/giftCard/create")
    public CommonResult<?> createGiftCard(@RequestBody UmsGiftCard giftCard) {
        // 生成随机卡号和密码逻辑可自行完善，这里假定前端传或者简单处理
        if (giftCard.getCardNo() == null) {
            giftCard.setCardNo("GC" + System.currentTimeMillis());
        }
        if (giftCard.getPassword() == null) {
            giftCard.setPassword("123456");
        }
        giftCard.setStatus(0); // 0 未激活
        boolean success = giftCardService.save(giftCard);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "删除礼品卡")
    @PostMapping("/giftCard/delete/{id}")
    public CommonResult<?> deleteGiftCard(@PathVariable("id") Long id) {
        boolean success = giftCardService.removeById(id);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }
}
