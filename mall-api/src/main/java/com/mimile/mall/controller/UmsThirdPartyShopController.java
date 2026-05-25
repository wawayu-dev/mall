package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.UmsThirdPartyShop;
import com.mimile.mall.service.UmsThirdPartyShopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/member/shop")
@Tag(name = "UmsThirdPartyShopController", description = "第三方个人店铺管理")
@RequiredArgsConstructor
public class UmsThirdPartyShopController {

    private final UmsThirdPartyShopService thirdPartyShopService;

    @Operation(summary = "开通个人店铺")
    @PostMapping("/open")
    public CommonResult<Boolean> openShop(@RequestBody UmsThirdPartyShop shop) {
        return CommonResult.success(thirdPartyShopService.save(shop));
    }

    @Operation(summary = "获取当前用户的店铺信息")
    @GetMapping("/info")
    public CommonResult<UmsThirdPartyShop> getShopInfo() {
        // TODO: 根据当前登录用户ID查询
        return CommonResult.success(new UmsThirdPartyShop());
    }
}
