package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsComboProduct;
import com.mimile.mall.entity.marketing.SmsFlashPromotion;
import com.mimile.mall.entity.marketing.SmsGroupActivity;
import com.mimile.mall.service.marketing.SmsComboProductService;
import com.mimile.mall.service.marketing.SmsFlashPromotionService;
import com.mimile.mall.service.marketing.SmsGroupActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "AdminPromotionController", description = "后台管理-促销活动管理")
@RequestMapping("/admin/promotion")
public class AdminPromotionController {

    @Autowired
    private SmsFlashPromotionService flashPromotionService;

    @Autowired
    private SmsGroupActivityService groupActivityService;

    @Autowired
    private SmsComboProductService comboProductService;

    @Operation(summary = "获取秒杀活动列表")
    @GetMapping("/flash/list")
    public CommonResult<CommonPage<SmsFlashPromotion>> getFlashList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<SmsFlashPromotion> page = new Page<>(pageNum, pageSize);
        Page<SmsFlashPromotion> result = flashPromotionService.page(page);
        return CommonResult.success(CommonPage.restPage(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "创建秒杀活动")
    @PostMapping("/flash/create")
    public CommonResult<Boolean> createFlash(@RequestBody SmsFlashPromotion flashPromotion) {
        return CommonResult.success(flashPromotionService.save(flashPromotion));
    }

    @Operation(summary = "更新秒杀活动")
    @PostMapping("/flash/update/{id}")
    public CommonResult<Boolean> updateFlash(@PathVariable("id") Long id, @RequestBody SmsFlashPromotion flashPromotion) {
        flashPromotion.setId(id);
        return CommonResult.success(flashPromotionService.updateById(flashPromotion));
    }

    @Operation(summary = "删除秒杀活动")
    @PostMapping("/flash/delete/{id}")
    public CommonResult<Boolean> deleteFlash(@PathVariable("id") Long id) {
        return CommonResult.success(flashPromotionService.removeById(id));
    }

    @Operation(summary = "获取团购活动列表")
    @GetMapping("/group/list")
    public CommonResult<CommonPage<SmsGroupActivity>> getGroupList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                   @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<SmsGroupActivity> page = new Page<>(pageNum, pageSize);
        Page<SmsGroupActivity> result = groupActivityService.page(page);
        return CommonResult.success(CommonPage.restPage(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "创建团购活动")
    @PostMapping("/group/create")
    public CommonResult<Boolean> createGroup(@RequestBody SmsGroupActivity groupActivity) {
        return CommonResult.success(groupActivityService.save(groupActivity));
    }

    @Operation(summary = "更新团购活动")
    @PostMapping("/group/update/{id}")
    public CommonResult<Boolean> updateGroup(@PathVariable("id") Long id, @RequestBody SmsGroupActivity groupActivity) {
        groupActivity.setId(id);
        return CommonResult.success(groupActivityService.updateById(groupActivity));
    }

    @Operation(summary = "删除团购活动")
    @PostMapping("/group/delete/{id}")
    public CommonResult<Boolean> deleteGroup(@PathVariable("id") Long id) {
        return CommonResult.success(groupActivityService.removeById(id));
    }

    @Operation(summary = "获取组合套餐列表")
    @GetMapping("/combo/list")
    public CommonResult<CommonPage<SmsComboProduct>> getComboList(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                  @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<SmsComboProduct> page = new Page<>(pageNum, pageSize);
        Page<SmsComboProduct> result = comboProductService.page(page);
        return CommonResult.success(CommonPage.restPage(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "创建组合套餐")
    @PostMapping("/combo/create")
    public CommonResult<Boolean> createCombo(@RequestBody SmsComboProduct comboProduct) {
        return CommonResult.success(comboProductService.save(comboProduct));
    }

    @Operation(summary = "更新组合套餐")
    @PostMapping("/combo/update/{id}")
    public CommonResult<Boolean> updateCombo(@PathVariable("id") Long id, @RequestBody SmsComboProduct comboProduct) {
        comboProduct.setId(id);
        return CommonResult.success(comboProductService.updateById(comboProduct));
    }

    @Operation(summary = "删除组合套餐")
    @PostMapping("/combo/delete/{id}")
    public CommonResult<Boolean> deleteCombo(@PathVariable("id") Long id) {
        return CommonResult.success(comboProductService.removeById(id));
    }
}
