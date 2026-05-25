package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.UmsMember;
import com.mimile.mall.service.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/member")
@Tag(name = "UmsMemberController", description = "会员登录注册及信息管理")
@RequiredArgsConstructor
public class UmsMemberController {

    private final UmsMemberService memberService;

    @Operation(summary = "会员注册")
    @PostMapping("/register")
    public CommonResult<UmsMember> register(@RequestBody UmsMember member) {
        UmsMember registeredMember = memberService.register(member);
        return CommonResult.success(registeredMember, "注册成功");
    }

    @Operation(summary = "会员登录")
    @PostMapping("/login")
    public CommonResult<String> login(@RequestParam("username") String username, @RequestParam("password") String password) {
        String token = memberService.login(username, password);
        return CommonResult.success(token, "登录成功");
    }

    @Operation(summary = "获取当前登录会员信息")
    @GetMapping("/info")
    public CommonResult<UmsMember> getMemberInfo() {
        // TODO: 从JWT上下文中获取当前用户ID
        return CommonResult.success(new UmsMember());
    }

    @Operation(summary = "修改会员信息")
    @PutMapping("/update")
    public CommonResult<Boolean> updateMemberInfo(@RequestBody UmsMember member) {
        return CommonResult.success(memberService.updateById(member));
    }
}
