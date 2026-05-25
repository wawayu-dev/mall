package com.mimile.mall.controller.member;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsGiftCard;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.member.UmsGiftCardService;
import com.mimile.mall.service.member.UmsMemberService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/member/giftCard")
@Tag(name = "UmsGiftCardController", description = "会员礼品卡管理")
@RequiredArgsConstructor
public class UmsGiftCardController {

    private final UmsGiftCardService giftCardService;
    private final UmsMemberService memberService;

    @Operation(summary = "绑定礼品卡")
    @PostMapping("/bind")
    public CommonResult<Boolean> bind(@RequestHeader("Authorization") String token, @RequestParam("cardNumber") String cardNumber, @RequestParam("password") String password) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        if (currentMember == null) {
            return CommonResult.failed("未登录");
        }
        
        LambdaQueryWrapper<UmsGiftCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsGiftCard::getCardNo, cardNumber)
               .eq(UmsGiftCard::getPassword, password);
        UmsGiftCard giftCard = giftCardService.getOne(wrapper);
        
        if (giftCard == null) {
            return CommonResult.failed("卡号或密码错误");
        }
        if (giftCard.getMemberId() != null) {
            return CommonResult.failed("该礼品卡已被绑定");
        }
        
        giftCard.setMemberId(currentMember.getId());
        giftCard.setBindTime(LocalDateTime.now());
        giftCard.setStatus(1); // 1: 已绑定
        return CommonResult.success(giftCardService.updateById(giftCard), "绑定成功");
    }

    @Operation(summary = "获取当前用户的礼品卡列表")
    @GetMapping("/list")
    public CommonResult<List<UmsGiftCard>> list(@RequestHeader("Authorization") String token) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        if (currentMember == null) {
            return CommonResult.failed("未登录");
        }
        LambdaQueryWrapper<UmsGiftCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsGiftCard::getMemberId, currentMember.getId());
        return CommonResult.success(giftCardService.list(wrapper));
    }
    
    @Operation(summary = "礼品卡抵扣(模拟)")
    @PostMapping("/deduct")
    public CommonResult<Boolean> deduct(@RequestHeader("Authorization") String token, @RequestParam("cardNumber") String cardNumber, @RequestParam("amount") BigDecimal amount) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        if (currentMember == null) {
            return CommonResult.failed("未登录");
        }
        
        LambdaQueryWrapper<UmsGiftCard> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsGiftCard::getCardNo, cardNumber)
               .eq(UmsGiftCard::getMemberId, currentMember.getId());
        UmsGiftCard giftCard = giftCardService.getOne(wrapper);
        
        if (giftCard == null) {
            return CommonResult.failed("未找到该礼品卡");
        }
        if (giftCard.getBalance().compareTo(amount) < 0) {
            return CommonResult.failed("余额不足");
        }
        
        giftCard.setBalance(giftCard.getBalance().subtract(amount));
        return CommonResult.success(giftCardService.updateById(giftCard), "抵扣成功");
    }
}
