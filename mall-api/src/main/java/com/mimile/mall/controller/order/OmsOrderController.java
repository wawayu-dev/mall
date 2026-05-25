package com.mimile.mall.controller.order;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.order.OmsOrder;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.order.OmsOrderService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@Tag(name = "OmsOrderController", description = "订单管理")
@RequiredArgsConstructor
public class OmsOrderController {

    private final OmsOrderService orderService;
    private final UmsMemberService memberService;

    @Operation(summary = "按状态分页获取用户订单列表")
    @GetMapping("/list")
    public CommonResult<List<OmsOrder>> list(@RequestParam(value = "status", defaultValue = "-1") Integer status,
                                             @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                             @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                             @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        List<OmsOrder> orderList = orderService.list(member.getId(), status, pageNum, pageSize);
        return CommonResult.success(orderList);
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/detail/{orderId}")
    public CommonResult<OmsOrder> detail(@PathVariable("orderId") Long orderId,
                                         @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        OmsOrder order = orderService.detail(orderId, member.getId());
        return CommonResult.success(order);
    }

    @Operation(summary = "取消订单")
    @PutMapping("/cancel/{orderId}")
    public CommonResult<Boolean> cancelOrder(@PathVariable("orderId") Long orderId,
                                             @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        orderService.cancelOrder(orderId, member.getId());
        return CommonResult.success(true, "取消成功");
    }

    @Operation(summary = "删除订单")
    @DeleteMapping("/delete/{orderId}")
    public CommonResult<Boolean> deleteOrder(@PathVariable("orderId") Long orderId,
                                             @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        try {
            orderService.deleteOrder(orderId, member.getId());
            return CommonResult.success(true, "删除成功");
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @Operation(summary = "确认收货")
    @PostMapping("/confirmReceive/{orderId}")
    public CommonResult<Boolean> confirmReceive(@PathVariable("orderId") Long orderId,
                                                @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        try {
            orderService.confirmReceive(orderId, member.getId());
            return CommonResult.success(true, "确认收货成功");
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }

    @Operation(summary = "查询订单物流")
    @GetMapping("/logistics/{orderId}")
    public CommonResult<Object> getLogistics(@PathVariable("orderId") Long orderId,
                                             @RequestHeader("Authorization") String token) {
        UmsMember member = memberService.getCurrentMember(token);
        try {
            Object logistics = orderService.getLogistics(orderId, member.getId());
            return CommonResult.success(logistics);
        } catch (Exception e) {
            return CommonResult.failed(e.getMessage());
        }
    }
}