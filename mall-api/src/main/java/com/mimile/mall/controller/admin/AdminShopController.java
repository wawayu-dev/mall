package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsThirdPartyShop;
import com.mimile.mall.service.member.UmsThirdPartyShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/shop")
@Tag(name = "AdminShopController", description = "后台-第三方店铺管理")
@RequiredArgsConstructor
public class AdminShopController {

    private final UmsThirdPartyShopService shopService;

    @Operation(summary = "分页获取店铺申请/列表")
    @GetMapping("/list")
    public CommonResult<CommonPage<UmsThirdPartyShop>> list(@RequestParam(value = "keyword", required = false) String keyword,
                                                            @RequestParam(value = "status", required = false) Integer status,
                                                            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<UmsThirdPartyShop> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsThirdPartyShop> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(UmsThirdPartyShop::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(UmsThirdPartyShop::getStatus, status);
        }
        wrapper.orderByDesc(UmsThirdPartyShop::getCreateTime);
        Page<UmsThirdPartyShop> shopPage = shopService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(shopPage.getRecords(), shopPage.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "审核/修改店铺状态")
    @PostMapping("/updateStatus/{id}")
    public CommonResult<?> updateStatus(@PathVariable("id") Long id,
                                        @RequestParam("status") Integer status) {
        UmsThirdPartyShop shop = new UmsThirdPartyShop();
        shop.setId(id);
        shop.setStatus(status); // 例如：0未审核，1已审核通过，2拒绝，3封禁
        boolean success = shopService.updateById(shop);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed("更新失败");
    }

    @Operation(summary = "获取店铺详情")
    @GetMapping("/{id}")
    public CommonResult<UmsThirdPartyShop> getItem(@PathVariable("id") Long id) {
        return CommonResult.success(shopService.getById(id));
    }
}
