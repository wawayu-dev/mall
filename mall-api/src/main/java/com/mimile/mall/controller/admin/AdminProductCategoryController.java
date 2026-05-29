package com.mimile.mall.controller.admin;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.product.PmsProductCategory;
import com.mimile.mall.service.product.PmsProductCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/productCategory")
@Tag(name = "AdminProductCategoryController", description = "后台管理-商品分类管理")
public class AdminProductCategoryController {

    @Autowired
    private PmsProductCategoryService productCategoryService;

    @Operation(summary = "获取商品分类树形结构")
    @GetMapping("/treeList")
    public CommonResult<List<Map<String, Object>>> treeList() {
        List<Map<String, Object>> list = productCategoryService.listWithTree();
        return CommonResult.success(list);
    }

    @Operation(summary = "创建商品分类")
    @PostMapping("/create")
    public CommonResult<Boolean> create(@RequestBody PmsProductCategory productCategory) {
        boolean success = productCategoryService.save(productCategory);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "修改商品分类")
    @PostMapping("/update/{id}")
    public CommonResult<Boolean> update(@PathVariable("id") Long id, @RequestBody PmsProductCategory productCategory) {
        productCategory.setId(id);
        boolean success = productCategoryService.updateById(productCategory);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "删除商品分类")
    @PostMapping("/delete/{id}")
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = productCategoryService.removeById(id);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "分页获取分类列表")
    @GetMapping("/list/{parentId}")
    public CommonResult<CommonPage<PmsProductCategory>> getList(@PathVariable("parentId") Long parentId,
                                                                @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<PmsProductCategory> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PmsProductCategory> wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(PmsProductCategory::getParentId, parentId).orderByDesc(PmsProductCategory::getSort);
        com.baomidou.mybatisplus.core.metadata.IPage<PmsProductCategory> resultPage = productCategoryService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(resultPage.getRecords(), resultPage.getTotal(), pageNum, pageSize));
    }
}
