package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.UmsMemberLevel;
import com.mimile.mall.service.UmsMemberLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/level")
@Tag(name = "UmsMemberLevelController", description = "会员等级体系管理")
@RequiredArgsConstructor
public class UmsMemberLevelController {

    private final UmsMemberLevelService memberLevelService;

    @Operation(summary = "获取所有会员等级列表")
    @GetMapping("/list")
    public CommonResult<List<UmsMemberLevel>> list() {
        return CommonResult.success(memberLevelService.list());
    }
}
