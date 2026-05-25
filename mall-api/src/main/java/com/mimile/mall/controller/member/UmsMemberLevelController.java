package com.mimile.mall.controller.member;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMemberLevel;
import com.mimile.mall.service.member.UmsMemberLevelService;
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

    @Operation(summary = "获取默认会员等级")
    @GetMapping("/default")
    public CommonResult<UmsMemberLevel> getDefaultLevel() {
        UmsMemberLevel defaultLevel = memberLevelService.getDefaultLevel();
        return CommonResult.success(defaultLevel);
    }

    @Operation(summary = "根据成长值计算当前会员等级")
    @GetMapping("/calculate")
    public CommonResult<UmsMemberLevel> calculateLevel(@RequestParam("growthPoint") Integer growthPoint) {
        UmsMemberLevel level = memberLevelService.calculateLevel(growthPoint);
        return CommonResult.success(level);
    }
}
