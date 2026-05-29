package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonPage;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/admin/member")
@Tag(name = "AdminMemberController", description = "后台-会员管理")
@RequiredArgsConstructor
public class AdminMemberController {

    private final UmsMemberService memberService;
    private final UmsMemberBalanceLogService balanceLogService;
    private final UmsIntegrationChangeHistoryService integrationLogService;

    @Operation(summary = "分页获取会员列表")
    @GetMapping("/list")
    public CommonResult<CommonPage<UmsMember>> list(@RequestParam(value = "keyword", required = false) String keyword,
                                                    @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<UmsMember> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsMember> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(UmsMember::getUsername, keyword)
                    .or().like(UmsMember::getPhone, keyword)
                    .or().like(UmsMember::getNickname, keyword);
        }
        wrapper.orderByDesc(UmsMember::getCreateTime);
        Page<UmsMember> memberPage = memberService.page(page, wrapper);
        // 为了安全，清空密码
        memberPage.getRecords().forEach(m -> m.setPassword(null));
        return CommonResult.success(CommonPage.restPage(memberPage.getRecords(), memberPage.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "获取会员详情")
    @GetMapping("/{id}")
    public CommonResult<UmsMember> getItem(@PathVariable("id") Long id) {
        UmsMember member = memberService.getById(id);
        if (member != null) {
            member.setPassword(null);
        }
        return CommonResult.success(member);
    }

    @Operation(summary = "修改会员余额")
    @PostMapping("/updateBalance/{id}")
    public CommonResult<?> updateBalance(@PathVariable("id") Long id,
                                         @RequestParam("amount") BigDecimal amount,
                                         @RequestParam("note") String note) {
        UmsMember member = memberService.getById(id);
        if (member == null) {
            return CommonResult.failed("会员不存在");
        }
        BigDecimal currentBalance = member.getBalance() == null ? BigDecimal.ZERO : member.getBalance();
        BigDecimal newBalance = currentBalance.add(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            return CommonResult.failed("余额不足");
        }
        member.setBalance(newBalance);
        memberService.updateById(member);

        // 记录日志
        UmsMemberBalanceLog log = new UmsMemberBalanceLog();
        log.setMemberId(id);
        log.setAmount(amount);
        log.setType(amount.compareTo(BigDecimal.ZERO) > 0 ? 1 : 2); // 简单区分 1充值/人工加，2扣款
        log.setNote(note);
        log.setCreateTime(LocalDateTime.now());
        balanceLogService.save(log);

        return CommonResult.success(null);
    }

    @Operation(summary = "修改会员积分")
    @PostMapping("/updateIntegration/{id}")
    public CommonResult<?> updateIntegration(@PathVariable("id") Long id,
                                             @RequestParam("amount") Integer amount,
                                             @RequestParam("note") String note) {
        UmsMember member = memberService.getById(id);
        if (member == null) {
            return CommonResult.failed("会员不存在");
        }
        Integer currentIntegration = member.getIntegration() == null ? 0 : member.getIntegration();
        Integer newIntegration = currentIntegration + amount;
        if (newIntegration < 0) {
            return CommonResult.failed("积分不足");
        }
        member.setIntegration(newIntegration);
        memberService.updateById(member);

        // 记录日志
        UmsIntegrationChangeHistory log = new UmsIntegrationChangeHistory();
        log.setMemberId(id);
        log.setChangeCount(amount);
        log.setChangeType(amount > 0 ? 0 : 1); // 0增加 1减少
        log.setSourceType(0); // 0后台调整
        log.setOperateMan("admin");
        log.setOperateNote(note);
        log.setCreateTime(LocalDateTime.now());
        integrationLogService.save(log);

        return CommonResult.success(null);
    }

    @Operation(summary = "分页获取余额记录")
    @GetMapping("/balanceLog/{id}")
    public CommonResult<CommonPage<UmsMemberBalanceLog>> balanceLog(@PathVariable("id") Long id,
                                                                    @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<UmsMemberBalanceLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsMemberBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsMemberBalanceLog::getMemberId, id).orderByDesc(UmsMemberBalanceLog::getCreateTime);
        Page<UmsMemberBalanceLog> logPage = balanceLogService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(logPage.getRecords(), logPage.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "分页获取积分记录")
    @GetMapping("/integrationLog/{id}")
    public CommonResult<CommonPage<UmsIntegrationChangeHistory>> integrationLog(@PathVariable("id") Long id,
                                                                                @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                                @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<UmsIntegrationChangeHistory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsIntegrationChangeHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsIntegrationChangeHistory::getMemberId, id).orderByDesc(UmsIntegrationChangeHistory::getCreateTime);
        Page<UmsIntegrationChangeHistory> logPage = integrationLogService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(logPage.getRecords(), logPage.getTotal(), pageNum, pageSize));
    }
}
