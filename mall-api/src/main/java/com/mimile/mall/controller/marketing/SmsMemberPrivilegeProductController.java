package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.marketing.SmsMemberPrivilegeProduct;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsMemberPrivilegeProductService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/marketing/privilege")
@Tag(name = "SmsMemberPrivilegeProductController", description = "会员特权商品管理")
@RequiredArgsConstructor
public class SmsMemberPrivilegeProductController {

    private final SmsMemberPrivilegeProductService privilegeProductService;
    private final UmsMemberService memberService;

    @Operation(summary = "获取当前会员可购买的特权商品列表")
    @GetMapping("/list")
    public CommonResult<CommonPage<SmsMemberPrivilegeProduct>> list(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                                    @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        CommonPage<SmsMemberPrivilegeProduct> page = privilegeProductService.listPrivilegeProducts(member.getLevelId(), pageNum, pageSize);
        return CommonResult.success(page);
    }
}
