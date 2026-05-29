package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMessage;
import com.mimile.mall.entity.product.PmsComment;
import com.mimile.mall.service.member.UmsMessageService;
import com.mimile.mall.service.product.PmsCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/admin/interaction")
@Tag(name = "AdminInteractionController", description = "后台-互动管理(站内信、评论审核)")
@RequiredArgsConstructor
public class AdminInteractionController {

    private final UmsMessageService messageService;
    private final PmsCommentService commentService;

    @Operation(summary = "下发站内信(指定用户或全体)")
    @PostMapping("/message/send")
    public CommonResult<?> sendMessage(@RequestBody UmsMessage message) {
        // 如果 memberId 为 0 或空，表示全局信件（具体实现可以往一张全局消息表插，或者遍历插入，这里简单处理）
        if (message.getMemberId() == null) {
            message.setMemberId(0L); // 0代表系统广播
        }
        message.setCreateTime(LocalDateTime.now());
        message.setReadStatus(0);
        boolean success = messageService.save(message);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "分页获取评论列表(审核)")
    @GetMapping("/comment/list")
    public CommonResult<CommonPage<PmsComment>> listComments(@RequestParam(value = "keyword", required = false) String keyword,
                                                             @RequestParam(value = "showStatus", required = false) Integer showStatus,
                                                             @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                             @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<PmsComment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsComment> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(PmsComment::getContent, keyword).or().like(PmsComment::getMemberNickname, keyword);
        }
        if (showStatus != null) {
            wrapper.eq(PmsComment::getShowStatus, showStatus);
        }
        wrapper.orderByDesc(PmsComment::getCreateTime);
        Page<PmsComment> commentPage = commentService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(commentPage.getRecords(), commentPage.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "修改评论显示状态(审核)")
    @PostMapping("/comment/updateStatus/{id}")
    public CommonResult<?> updateCommentStatus(@PathVariable("id") Long id, @RequestParam("showStatus") Integer showStatus) {
        PmsComment comment = new PmsComment();
        comment.setId(id);
        comment.setShowStatus(showStatus); // 1 显示，0 隐藏
        boolean success = commentService.updateById(comment);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }

    @Operation(summary = "删除评论")
    @PostMapping("/comment/delete/{id}")
    public CommonResult<?> deleteComment(@PathVariable("id") Long id) {
        boolean success = commentService.removeById(id);
        if (success) {
            return CommonResult.success(null);
        }
        return CommonResult.failed();
    }
}
