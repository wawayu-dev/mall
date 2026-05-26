package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsFlashPromotion;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsFlashPromotionService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/promotion/flash")
@Tag(name = "SmsFlashPromotionController", description = "秒杀/限时抢购管理")
@RequiredArgsConstructor
public class SmsFlashPromotionController {

    private final SmsFlashPromotionService flashPromotionService;
    private final UmsMemberService memberService;

    @Operation(summary = "获取当前生效的秒杀活动")
    @GetMapping("/active")
    public CommonResult<List<SmsFlashPromotion>> getActivePromotions() {
        return CommonResult.success(flashPromotionService.getActivePromotions());
    }

    @Operation(summary = "立即秒杀抢购")
    @PostMapping("/seckill/{promotionId}")
    public CommonResult<Boolean> doSecKill(@PathVariable("promotionId") Long promotionId, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        boolean success = flashPromotionService.doSecKill(promotionId, member.getId());
        if (success) {
            return CommonResult.success(true, "抢购成功");
        }
        return CommonResult.failed("抢购失败或库存不足");
    }
}
