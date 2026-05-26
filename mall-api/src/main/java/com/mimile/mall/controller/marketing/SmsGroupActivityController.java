package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsGroupActivity;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsGroupActivityService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/promotion/group")
@Tag(name = "SmsGroupActivityController", description = "团购活动管理")
@RequiredArgsConstructor
public class SmsGroupActivityController {

    private final SmsGroupActivityService groupActivityService;
    private final UmsMemberService memberService;

    @Operation(summary = "获取当前生效的团购活动")
    @GetMapping("/active")
    public CommonResult<List<SmsGroupActivity>> getActiveActivities() {
        return CommonResult.success(groupActivityService.getActiveActivities());
    }

    @Operation(summary = "立即参团")
    @PostMapping("/join/{activityId}")
    public CommonResult<Boolean> join(@PathVariable("activityId") Long activityId, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        boolean success = groupActivityService.joinActivity(activityId, member.getId());
        if (success) {
            return CommonResult.success(true, "参团成功");
        }
        return CommonResult.failed("参团失败");
    }
}
