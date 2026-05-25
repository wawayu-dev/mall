package com.mimile.mall.controller.member;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMemberHistory;
import com.mimile.mall.service.member.UmsMemberHistoryService;
import com.mimile.mall.service.member.UmsMemberService;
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
    private final UmsMemberService memberService;

    @Operation(summary = "添加浏览记录")
    @PostMapping("/add")
    public CommonResult<Boolean> add(@RequestBody UmsMemberHistory history, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        history.setMemberId(member.getId());
        history.setMemberNickname(member.getNickname());
        history.setMemberIcon(member.getAvatar());
        memberHistoryService.add(history);
        return CommonResult.success(true, "添加成功");
    }

    @Operation(summary = "获取浏览记录列表")
    @GetMapping("/list")
    public CommonResult<List<UmsMemberHistory>> list(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                     @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                     @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        List<UmsMemberHistory> historyList = memberHistoryService.list(member.getId(), pageNum, pageSize);
        return CommonResult.success(historyList);
    }

    @Operation(summary = "删除指定浏览记录")
    @DeleteMapping("/delete")
    public CommonResult<Boolean> delete(@RequestParam("ids") List<Long> ids, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        memberHistoryService.delete(ids, member.getId());
        return CommonResult.success(true, "删除成功");
    }

    @Operation(summary = "清空浏览记录")
    @DeleteMapping("/clear")
    public CommonResult<Boolean> clear(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        memberHistoryService.clear(member.getId());
        return CommonResult.success(true, "清空成功");
    }
}
