package com.mimile.mall.controller.member;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMemberAddress;
import com.mimile.mall.service.member.UmsMemberAddressService;
import com.mimile.mall.service.member.UmsMemberService;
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
    private final UmsMemberService memberService;

    @Operation(summary = "添加收货地址")
    @PostMapping("/add")
    public CommonResult<Integer> add(@RequestBody UmsMemberAddress address, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        address.setMemberId(member.getId());
        int count = memberAddressService.add(address);
        if (count > 0) {
            return CommonResult.success(count, "添加成功");
        }
        return CommonResult.failed("添加失败");
    }

    @Operation(summary = "删除收货地址")
    @DeleteMapping("/delete/{id}")
    public CommonResult<Integer> delete(@PathVariable("id") Long id, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        int count = memberAddressService.delete(id, member.getId());
        if (count > 0) {
            return CommonResult.success(count, "删除成功");
        }
        return CommonResult.failed("删除失败");
    }

    @Operation(summary = "修改收货地址")
    @PutMapping("/update/{id}")
    public CommonResult<Integer> update(@PathVariable("id") Long id, @RequestBody UmsMemberAddress address, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        address.setMemberId(member.getId());
        int count = memberAddressService.update(id, address);
        if (count > 0) {
            return CommonResult.success(count, "修改成功");
        }
        return CommonResult.failed("修改失败");
    }

    @Operation(summary = "获取所有收货地址")
    @GetMapping("/list")
    public CommonResult<List<UmsMemberAddress>> list(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        List<UmsMemberAddress> addressList = memberAddressService.list(member.getId());
        return CommonResult.success(addressList);
    }

    @Operation(summary = "获取收货地址详情")
    @GetMapping("/{id}")
    public CommonResult<UmsMemberAddress> getItem(@PathVariable("id") Long id, @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        UmsMemberAddress address = memberAddressService.getItem(id, member.getId());
        return CommonResult.success(address);
    }
}
