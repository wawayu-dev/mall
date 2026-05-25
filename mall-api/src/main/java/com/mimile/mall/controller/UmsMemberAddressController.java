package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.UmsMemberAddress;
import com.mimile.mall.service.UmsMemberAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/address")
@Tag(name = "UmsMemberAddressController", description = "会员收货地址管理")
@RequiredArgsConstructor
public class UmsMemberAddressController {

    private final UmsMemberAddressService memberAddressService;

    @Operation(summary = "添加收货地址")
    @PostMapping("/add")
    public CommonResult<Boolean> add(@RequestBody UmsMemberAddress address) {
        return CommonResult.success(memberAddressService.save(address));
    }

    @Operation(summary = "删除收货地址")
    @DeleteMapping("/delete/{id}")
    public CommonResult<Boolean> delete(@PathVariable("id") Long id) {
        return CommonResult.success(memberAddressService.removeById(id));
    }

    @Operation(summary = "修改收货地址")
    @PutMapping("/update")
    public CommonResult<Boolean> update(@RequestBody UmsMemberAddress address) {
        return CommonResult.success(memberAddressService.updateById(address));
    }

    @Operation(summary = "获取当前用户的收货地址列表")
    @GetMapping("/list")
    public CommonResult<List<UmsMemberAddress>> list() {
        // TODO: 根据当前登录用户ID查询
        return CommonResult.success(memberAddressService.list());
    }
}
