package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsComboProduct;
import com.mimile.mall.service.marketing.SmsComboProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/promotion/combo")
@Tag(name = "SmsComboProductController", description = "组合套餐推荐")
@RequiredArgsConstructor
public class SmsComboProductController {

    private final SmsComboProductService comboProductService;

    @Operation(summary = "获取所有组合套餐")
    @GetMapping("/active")
    public CommonResult<List<SmsComboProduct>> getActiveCombos() {
        return CommonResult.success(comboProductService.getActiveCombos());
    }

    @Operation(summary = "计算组合套餐优惠价")
    @GetMapping("/price/{comboId}")
    public CommonResult<BigDecimal> calculateComboPrice(@PathVariable("comboId") Long comboId) {
        return CommonResult.success(comboProductService.calculateComboPrice(comboId));
    }
}
