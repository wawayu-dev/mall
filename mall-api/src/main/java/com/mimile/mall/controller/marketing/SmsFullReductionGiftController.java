package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsFullReductionGift;
import com.mimile.mall.service.marketing.SmsFullReductionGiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/promotion/full-reduction")
@Tag(name = "SmsFullReductionGiftController", description = "满赠活动管理")
@RequiredArgsConstructor
public class SmsFullReductionGiftController {

    private final SmsFullReductionGiftService fullReductionGiftService;

    @Operation(summary = "获取当前生效的满赠活动")
    @GetMapping("/active")
    public CommonResult<List<SmsFullReductionGift>> getActiveGifts() {
        return CommonResult.success(fullReductionGiftService.getActiveGifts());
    }

    @Operation(summary = "根据订单金额计算满赠/满减")
    @GetMapping("/calculate")
    public CommonResult<SmsFullReductionGift> calculateGift(@RequestParam("orderAmount") BigDecimal orderAmount) {
        return CommonResult.success(fullReductionGiftService.calculateGift(orderAmount));
    }
}
