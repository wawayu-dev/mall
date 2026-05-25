package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.UmsMemberHistory;
import com.mimile.mall.service.UmsMemberHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/history")
@Tag(name = "UmsMemberHistoryController", description = "会员浏览记录管理")
@RequiredArgsConstructor
public class UmsMemberHistoryController {

    private final UmsMemberHistoryService memberHistoryService;

    @Operation(summary = "添加浏览记录")
    @PostMapping("/add")
    public CommonResult<Boolean> add(@RequestBody UmsMemberHistory history) {
        return CommonResult.success(memberHistoryService.save(history));
    }

    @Operation(summary = "获取当前用户的浏览记录")
    @GetMapping("/list")
    public CommonResult<List<UmsMemberHistory>> list() {
        // TODO: 根据当前登录用户ID查询
        return CommonResult.success(memberHistoryService.list());
    }
}
