package com.mimile.mall.controller.admin;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.product.PmsProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/product")
@Tag(name = "AdminProductController", description = "后台管理-商品管理")
public class AdminProductController {

    @Autowired
    private PmsProductService productService;

    @Operation(summary = "查询商品列表")
    @GetMapping("/list")
    public CommonResult<CommonPage<PmsProduct>> getList(@RequestParam(value = "keyword", required = false) String keyword,
                                                        @RequestParam(value = "categoryId", required = false) Long categoryId,
                                                        @RequestParam(value = "publishStatus", required = false) Integer publishStatus,
                                                        @RequestParam(value = "newStatus", required = false) Integer newStatus,
                                                        @RequestParam(value = "recommandStatus", required = false) Integer recommandStatus,
                                                        @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<PmsProduct> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PmsProduct> wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(PmsProduct::getName, keyword).or().like(PmsProduct::getProductSn, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(PmsProduct::getCategoryId, categoryId);
        }
        if (publishStatus != null) {
            wrapper.eq(PmsProduct::getPublishStatus, publishStatus);
        }
        if (newStatus != null) {
            wrapper.eq(PmsProduct::getNewStatus, newStatus);
        }
        if (recommandStatus != null) {
            wrapper.eq(PmsProduct::getRecommandStatus, recommandStatus);
        }
        wrapper.orderByDesc(PmsProduct::getId);
        
        com.baomidou.mybatisplus.core.metadata.IPage<PmsProduct> resultPage = productService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(resultPage.getRecords(), resultPage.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "创建商品")
    @PostMapping("/create")
    public CommonResult<Boolean> create(@RequestBody PmsProduct product) {
        boolean success = productService.save(product);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "更新商品")
    @PostMapping("/update/{id}")
    public CommonResult<Boolean> update(@PathVariable("id") Long id, @RequestBody PmsProduct product) {
        product.setId(id);
        boolean success = productService.updateById(product);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "批量修改删除状态 (逻辑删除或物理删除)")
    @PostMapping("/delete/{id}")
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = productService.removeById(id);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "批量上下架")
    @PostMapping("/update/publishStatus")
    public CommonResult<Boolean> updatePublishStatus(@RequestParam("ids") List<Long> ids, @RequestParam("publishStatus") Integer publishStatus) {
        List<PmsProduct> products = ids.stream().map(id -> {
            PmsProduct p = new PmsProduct();
            p.setId(id);
            p.setPublishStatus(publishStatus);
            return p;
        }).toList();
        boolean success = productService.updateBatchById(products);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "批量设为新品")
    @PostMapping("/update/newStatus")
    public CommonResult<Boolean> updateNewStatus(@RequestParam("ids") List<Long> ids, @RequestParam("newStatus") Integer newStatus) {
        List<PmsProduct> products = ids.stream().map(id -> {
            PmsProduct p = new PmsProduct();
            p.setId(id);
            p.setNewStatus(newStatus);
            return p;
        }).toList();
        boolean success = productService.updateBatchById(products);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "批量设为推荐(特卖/热卖)")
    @PostMapping("/update/recommandStatus")
    public CommonResult<Boolean> updateRecommandStatus(@RequestParam("ids") List<Long> ids, @RequestParam("recommandStatus") Integer recommandStatus) {
        List<PmsProduct> products = ids.stream().map(id -> {
            PmsProduct p = new PmsProduct();
            p.setId(id);
            p.setRecommandStatus(recommandStatus);
            return p;
        }).toList();
        boolean success = productService.updateBatchById(products);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }
}
