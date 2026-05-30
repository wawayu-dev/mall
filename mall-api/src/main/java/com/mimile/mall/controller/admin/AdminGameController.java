package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsGameConfig;
import com.mimile.mall.entity.marketing.SmsGameRecord;
import com.mimile.mall.entity.marketing.SmsPointsMallProduct;
import com.mimile.mall.service.marketing.SmsGameConfigService;
import com.mimile.mall.service.marketing.SmsGameRecordService;
import com.mimile.mall.service.marketing.SmsPointsMallProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "AdminGameController", description = "后台管理-游戏与专区管理")
@RequestMapping("/admin/game")
public class AdminGameController {

    @Autowired
    private SmsPointsMallProductService pointsMallProductService;

    @Autowired
    private SmsGameConfigService gameConfigService;

    @Autowired
    private SmsGameRecordService gameRecordService;

    @Operation(summary = "获取积分商城商品")
    @GetMapping("/pointsMall/list")
    public CommonResult<CommonPage<SmsPointsMallProduct>> getPointsMallList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<SmsPointsMallProduct> page = new Page<>(pageNum, pageSize);
        Page<SmsPointsMallProduct> result = pointsMallProductService.page(page);
        return CommonResult.success(CommonPage.restPage(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "创建积分商城商品")
    @PostMapping("/pointsMall/create")
    public CommonResult<Boolean> createPointsMallProduct(@RequestBody SmsPointsMallProduct pointsMallProduct) {
        return CommonResult.success(pointsMallProductService.save(pointsMallProduct));
    }

    @Operation(summary = "更新积分商城商品")
    @PostMapping("/pointsMall/update/{id}")
    public CommonResult<Boolean> updatePointsMallProduct(@PathVariable("id") Long id, @RequestBody SmsPointsMallProduct pointsMallProduct) {
        pointsMallProduct.setId(id);
        return CommonResult.success(pointsMallProductService.updateById(pointsMallProduct));
    }

    @Operation(summary = "删除积分商城商品")
    @PostMapping("/pointsMall/delete/{id}")
    public CommonResult<Boolean> deletePointsMallProduct(@PathVariable("id") Long id) {
        return CommonResult.success(pointsMallProductService.removeById(id));
    }

    @Operation(summary = "获取小游戏配置")
    @GetMapping("/config/list")
    public CommonResult<CommonPage<SmsGameConfig>> getConfigList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                 @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        try {
            Page<SmsGameConfig> page = new Page<>(pageNum, pageSize);
            Page<SmsGameConfig> result = gameConfigService.page(page);
            return CommonResult.success(CommonPage.restPage(result.getRecords(), result.getTotal(), pageNum, pageSize));
        } catch (Exception e) {
            return CommonResult.success(CommonPage.restPage(java.util.List.of(), 0L, pageNum, pageSize));
        }
    }

    @Operation(summary = "创建小游戏配置")
    @PostMapping("/config/create")
    public CommonResult<Boolean> createGameConfig(@RequestBody SmsGameConfig gameConfig) {
        try {
            return CommonResult.success(gameConfigService.save(gameConfig));
        } catch (Exception e) {
            return CommonResult.success(false);
        }
    }

    @Operation(summary = "更新小游戏配置")
    @PostMapping("/config/update/{id}")
    public CommonResult<Boolean> updateGameConfig(@PathVariable("id") Long id, @RequestBody SmsGameConfig gameConfig) {
        try {
            gameConfig.setId(id);
            return CommonResult.success(gameConfigService.updateById(gameConfig));
        } catch (Exception e) {
            return CommonResult.success(false);
        }
    }

    @Operation(summary = "删除小游戏配置")
    @PostMapping("/config/delete/{id}")
    public CommonResult<Boolean> deleteGameConfig(@PathVariable("id") Long id) {
        try {
            return CommonResult.success(gameConfigService.removeById(id));
        } catch (Exception e) {
            return CommonResult.success(false);
        }
    }

    @Operation(summary = "获取抽奖记录")
    @GetMapping("/record/list")
    public CommonResult<CommonPage<SmsGameRecord>> getRecordList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                 @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<SmsGameRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsGameRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SmsGameRecord::getCreateTime);
        Page<SmsGameRecord> result = gameRecordService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }
}
