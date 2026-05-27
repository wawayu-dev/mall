package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsPointsMallProduct;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsPointsMallProductService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/marketing/points")
@Tag(name = "SmsPointsMallProductController", description = "积分商城兑换管理")
@RequiredArgsConstructor
public class SmsPointsMallProductController {

    private final SmsPointsMallProductService pointsMallProductService;
    private final UmsMemberService memberService;

    @Operation(summary = "获取积分商城商品列表")
    @GetMapping("/list")
    public CommonResult<CommonPage<SmsPointsMallProduct>> list(@RequestParam(value = "type", required = false) Integer type,
                                                               @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                               @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        CommonPage<SmsPointsMallProduct> page = pointsMallProductService.listProducts(type, pageNum, pageSize);
        return CommonResult.success(page);
    }

    @Operation(summary = "积分兑换商品/优惠券")
    @PostMapping("/exchange/{mallProductId}")
    public CommonResult<Boolean> exchange(@PathVariable("mallProductId") Long mallProductId,
                                          @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        try {
            pointsMallProductService.exchange(mallProductId, member);
            return CommonResult.success(true, "兑换成功");
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }
}
