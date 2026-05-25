package com.mimile.mall.controller.product;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.service.product.PmsProductCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/productCategory")
@Tag(name = "PmsProductCategoryController", description = "商品分类管理")
public class PmsProductCategoryController {

    @Autowired
    private PmsProductCategoryService productCategoryService;

    @Operation(summary = "获取商品分类树形结构")
    @GetMapping("/treeList")
    public CommonResult<List<Map<String, Object>>> treeList() {
        List<Map<String, Object>> list = productCategoryService.listWithTree();
        return CommonResult.success(list);
    }
}
