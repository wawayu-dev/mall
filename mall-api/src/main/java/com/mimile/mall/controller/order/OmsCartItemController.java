package com.mimile.mall.controller.order;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.order.OmsCartItem;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.order.OmsCartItemService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@Tag(name = "OmsCartItemController", description = "购物车管理")
@RequiredArgsConstructor
public class OmsCartItemController {

    private final OmsCartItemService cartItemService;
    private final UmsMemberService memberService;

    @Operation(summary = "添加商品到购物车")
    @PostMapping("/add")
    public CommonResult<OmsCartItem> add(@RequestBody OmsCartItem cartItem,
                                         @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        cartItem.setMemberNickname(member.getNickname());
        OmsCartItem addedCartItem = cartItemService.add(cartItem, member.getId());
        return CommonResult.success(addedCartItem);
    }

    @Operation(summary = "获取当前会员的购物车列表")
    @GetMapping("/list")
    public CommonResult<List<OmsCartItem>> list(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        List<OmsCartItem> cartItemList = cartItemService.list(member.getId());
        return CommonResult.success(cartItemList);
    }

    @Operation(summary = "修改购物车中某个商品的数量")
    @PutMapping("/update/quantity")
    public CommonResult<Boolean> updateQuantity(@RequestParam("id") Long id,
                                                @RequestParam("quantity") Integer quantity,
                                                @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        boolean success = cartItemService.updateQuantity(id, member.getId(), quantity);
        if (success) {
            return CommonResult.success(true);
        }
        return CommonResult.failed("修改失败，未找到该商品");
    }

    @Operation(summary = "删除购物车中的某个或多个商品")
    @PostMapping("/delete")
    public CommonResult<Integer> delete(@RequestParam("ids") List<Long> ids,
                                        @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        int count = cartItemService.delete(ids, member.getId());
        return CommonResult.success(count);
    }

    @Operation(summary = "清空当前会员的购物车")
    @PostMapping("/clear")
    public CommonResult<Integer> clear(@RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        int count = cartItemService.clear(member.getId());
        return CommonResult.success(count);
    }
}
