package com.mimile.mall.controller.member;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsThirdPartyShop;
import com.mimile.mall.service.product.PmsProductService;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.member.UmsThirdPartyShopService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/member/shop")
@Tag(name = "UmsThirdPartyShopController", description = "第三方个人店铺管理")
@RequiredArgsConstructor
public class UmsThirdPartyShopController {

    private final UmsThirdPartyShopService thirdPartyShopService;
    private final UmsMemberService memberService;
    private final PmsProductService productService;

    @Operation(summary = "开通个人店铺")
    @PostMapping("/open")
    public CommonResult<Boolean> openShop(@RequestHeader("Authorization") String token, @RequestBody UmsThirdPartyShop shop) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        if (currentMember == null) {
            return CommonResult.failed("未登录");
        }
        
        // 检查是否已经开店
        LambdaQueryWrapper<UmsThirdPartyShop> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsThirdPartyShop::getMemberId, currentMember.getId());
        if (thirdPartyShopService.count(wrapper) > 0) {
            return CommonResult.failed("您已经开通了店铺");
        }
        
        shop.setMemberId(currentMember.getId());
        shop.setStatus(1); // 1: 正常营业
        shop.setCreateTime(LocalDateTime.now());
        return CommonResult.success(thirdPartyShopService.save(shop));
    }

    @Operation(summary = "获取当前用户的店铺信息")
    @GetMapping("/info")
    public CommonResult<UmsThirdPartyShop> getShopInfo(@RequestHeader("Authorization") String token) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        if (currentMember == null) {
            return CommonResult.failed("未登录");
        }
        LambdaQueryWrapper<UmsThirdPartyShop> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsThirdPartyShop::getMemberId, currentMember.getId());
        UmsThirdPartyShop shop = thirdPartyShopService.getOne(wrapper);
        if (shop == null) {
            return CommonResult.failed("未找到店铺");
        }
        return CommonResult.success(shop);
    }
    
    @Operation(summary = "店铺添加商品")
    @PostMapping("/product/add")
    public CommonResult<Boolean> addProduct(@RequestHeader("Authorization") String token, @RequestBody PmsProduct product) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        if (currentMember == null) {
            return CommonResult.failed("未登录");
        }
        LambdaQueryWrapper<UmsThirdPartyShop> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsThirdPartyShop::getMemberId, currentMember.getId());
        UmsThirdPartyShop shop = thirdPartyShopService.getOne(wrapper);
        if (shop == null) {
            return CommonResult.failed("未找到店铺，请先开店");
        }
        
        product.setShopId(shop.getId());
        product.setCreateTime(LocalDateTime.now());
        product.setPublishStatus(1); // 默认上架
        return CommonResult.success(productService.save(product));
    }
    
    @Operation(summary = "查看店铺分成(模拟计算)")
    @GetMapping("/revenue")
    public CommonResult<BigDecimal> getRevenue(@RequestHeader("Authorization") String token) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        if (currentMember == null) {
            return CommonResult.failed("未登录");
        }
        LambdaQueryWrapper<UmsThirdPartyShop> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsThirdPartyShop::getMemberId, currentMember.getId());
        UmsThirdPartyShop shop = thirdPartyShopService.getOne(wrapper);
        if (shop == null) {
            return CommonResult.failed("未找到店铺");
        }
        
        // 简单模拟分成收入计算，实际应从订单或分佣记录表查询
        // 这里假设基础分成为店铺 ID * 100
        BigDecimal revenue = new BigDecimal(shop.getId()).multiply(new BigDecimal("100.00"));
        return CommonResult.success(revenue);
    }
}
