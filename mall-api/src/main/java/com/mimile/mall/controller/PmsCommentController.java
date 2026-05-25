package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.PmsComment;
import com.mimile.mall.service.PmsCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/comment")
@Tag(name = "PmsCommentController", description = "会员评论与晒单管理")
@RequiredArgsConstructor
public class PmsCommentController {

    private final PmsCommentService commentService;

    @Operation(summary = "添加商品评价与晒单")
    @PostMapping("/add")
    public CommonResult<Boolean> add(@RequestBody PmsComment comment) {
        // TODO: 赠送积分逻辑
        return CommonResult.success(commentService.save(comment));
    }

    @Operation(summary = "获取当前用户的评价列表")
    @GetMapping("/list")
    public CommonResult<List<PmsComment>> list() {
        // TODO: 根据当前登录用户ID查询
        return CommonResult.success(commentService.list());
    }
}