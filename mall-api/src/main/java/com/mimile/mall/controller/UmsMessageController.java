package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.UmsMessage;
import com.mimile.mall.service.UmsMessageService;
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

    @Operation(summary = "获取当前用户的站内信列表")
    @GetMapping("/list")
    public CommonResult<List<UmsMessage>> list(@RequestParam(value = "readStatus", required = false) Integer readStatus) {
        // TODO: 根据当前登录用户ID和状态查询
        return CommonResult.success(messageService.list());
    }

    @Operation(summary = "将消息标记为已读")
    @PutMapping("/read/{messageId}")
    public CommonResult<Boolean> markAsRead(@PathVariable("messageId") Long messageId) {
        UmsMessage message = new UmsMessage();
        message.setId(messageId);
        message.setReadStatus(1);
        return CommonResult.success(messageService.updateById(message));
    }
}