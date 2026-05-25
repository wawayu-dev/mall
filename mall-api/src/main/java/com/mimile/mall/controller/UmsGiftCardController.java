package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.UmsGiftCard;
import com.mimile.mall.service.UmsGiftCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/giftCard")
@Tag(name = "UmsGiftCardController", description = "会员礼品卡管理")
@RequiredArgsConstructor
public class UmsGiftCardController {

    private final UmsGiftCardService giftCardService;

    @Operation(summary = "绑定礼品卡")
    @PostMapping("/bind")
    public CommonResult<Boolean> bind(@RequestParam("cardNumber") String cardNumber, @RequestParam("password") String password) {
        // TODO: 验证礼品卡密码并绑定到当前用户
        return CommonResult.success(true, "绑定成功");
    }

    @Operation(summary = "获取当前用户的礼品卡列表")
    @GetMapping("/list")
    public CommonResult<List<UmsGiftCard>> list() {
        // TODO: 根据当前登录用户ID查询
        return CommonResult.success(giftCardService.list());
    }
}
