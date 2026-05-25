package com.mimile.mall.controller.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsIntegrationChangeHistory;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMemberBalanceLog;
import com.mimile.mall.service.member.UmsIntegrationChangeHistoryService;
import com.mimile.mall.service.member.UmsMemberBalanceLogService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/member/finance")
@Tag(name = "UmsMemberFinanceController", description = "会员财务管理(余额、积分、历史)")
@RequiredArgsConstructor
public class UmsMemberFinanceController {

    private final UmsMemberService memberService;
    private final UmsMemberBalanceLogService balanceLogService;
    private final UmsIntegrationChangeHistoryService integrationHistoryService;

    @Operation(summary = "获取当前会员财务概览(余额和积分)")
    @GetMapping("/summary")
    public CommonResult<Map<String, Object>> getFinanceSummary(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        Map<String, Object> summary = new HashMap<>();
        summary.put("balance", member.getBalance());
        summary.put("integration", member.getIntegration());
        summary.put("historyIntegration", member.getHistoryIntegration());
        return CommonResult.success(summary);
    }

    @Operation(summary = "获取当前会员余额变动记录")
    @GetMapping("/balance/history")
    public CommonResult<List<UmsMemberBalanceLog>> getBalanceHistory(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        List<UmsMemberBalanceLog> history = balanceLogService.list(
                new LambdaQueryWrapper<UmsMemberBalanceLog>()
                        .eq(UmsMemberBalanceLog::getMemberId, member.getId())
                        .orderByDesc(UmsMemberBalanceLog::getCreateTime)
        );
        return CommonResult.success(history);
    }

    @Operation(summary = "获取当前会员积分变动记录")
    @GetMapping("/integration/history")
    public CommonResult<List<UmsIntegrationChangeHistory>> getIntegrationHistory(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        List<UmsIntegrationChangeHistory> history = integrationHistoryService.list(
                new LambdaQueryWrapper<UmsIntegrationChangeHistory>()
                        .eq(UmsIntegrationChangeHistory::getMemberId, member.getId())
                        .orderByDesc(UmsIntegrationChangeHistory::getCreateTime)
        );
        return CommonResult.success(history);
    }
}