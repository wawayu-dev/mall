package com.mimile.mall.controller.member;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMessage;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.member.UmsMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/message")
@Tag(name = "UmsMessageController", description = "会员站内信管理")
@RequiredArgsConstructor
public class UmsMessageController {

    private final UmsMessageService messageService;
    private final UmsMemberService memberService;

    @Operation(summary = "获取当前用户的站内信列表")
    @GetMapping("/list")
    public CommonResult<List<UmsMessage>> list(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "readStatus", required = false) Integer readStatus,
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        List<UmsMessage> list = messageService.listMessages(currentMember.getId(), readStatus, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @Operation(summary = "将消息标记为已读")
    @PutMapping("/read/{messageId}")
    public CommonResult<Boolean> markAsRead(
            @RequestHeader("Authorization") String token,
            @PathVariable("messageId") Long messageId) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        boolean success = messageService.markAsRead(messageId, currentMember.getId());
        return CommonResult.success(success);
    }

    @Operation(summary = "删除消息")
    @DeleteMapping("/delete/{messageId}")
    public CommonResult<Boolean> deleteMessage(
            @RequestHeader("Authorization") String token,
            @PathVariable("messageId") Long messageId) {
        UmsMember currentMember = memberService.getCurrentMember(token);
        boolean success = messageService.deleteMessage(messageId, currentMember.getId());
        return CommonResult.success(success);
    }

    @Operation(summary = "测试用: 系统发送站内信")
    @PostMapping("/send")
    public CommonResult<String> sendMessage(@RequestBody UmsMessage message) {
        messageService.addMessage(message);
        return CommonResult.success("发送成功");
    }
}