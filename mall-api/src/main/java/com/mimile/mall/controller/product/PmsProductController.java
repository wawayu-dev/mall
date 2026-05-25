package com.mimile.mall.controller.product;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.product.PmsProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
@Tag(name = "PmsProductController", description = "商品管理")
public class PmsProductController {

    @Autowired
    private PmsProductService productService;

    @Operation(summary = "综合搜索、筛选、排序商品")
    @GetMapping("/search")
    public CommonResult<CommonPage<PmsProduct>> search(@RequestParam(value = "keyword", required = false) String keyword,
                                                       @RequestParam(value = "categoryId", required = false) Long categoryId,
                                                       @RequestParam(value = "sort", required = false, defaultValue = "0") Integer sort,
                                                       @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                                       @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        CommonPage<PmsProduct> productList = productService.search(keyword, categoryId, sort, pageNum, pageSize);
        return CommonResult.success(productList);
    }

    @Operation(summary = "获取最新商品")
    @GetMapping("/new")
    public CommonResult<CommonPage<PmsProduct>> listNew(@RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                                        @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        CommonPage<PmsProduct> productList = productService.listNew(pageNum, pageSize);
        return CommonResult.success(productList);
    }

    @Operation(summary = "获取特卖商品")
    @GetMapping("/promotion")
    public CommonResult<CommonPage<PmsProduct>> listPromotion(@RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                                              @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        CommonPage<PmsProduct> productList = productService.listPromotion(pageNum, pageSize);
        return CommonResult.success(productList);
    }

    @Operation(summary = "获取热卖商品")
    @GetMapping("/hot")
    public CommonResult<CommonPage<PmsProduct>> listHot(@RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                                        @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        CommonPage<PmsProduct> productList = productService.listHot(pageNum, pageSize);
        return CommonResult.success(productList);
    }

    @Operation(summary = "获取商品详情")
    @GetMapping("/detail/{id}")
    public CommonResult<PmsProduct> detail(@PathVariable("id") Long id) {
        PmsProduct product = productService.getProductDetail(id);
        return CommonResult.success(product);
    }
}
