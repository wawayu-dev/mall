package com.mimile.mall.controller;

import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.OmsOrder;
import com.mimile.mall.service.OmsOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/member/order")
@Tag(name = "OmsOrderController", description = "会员订单记录及物流管理")
@RequiredArgsConstructor
public class OmsOrderController {

    private final OmsOrderService orderService;

    @Operation(summary = "获取当前用户的订单列表")
    @GetMapping("/list")
    public CommonResult<List<OmsOrder>> list(@RequestParam(value = "status", required = false) Integer status) {
        // TODO: 根据当前登录用户ID和订单状态查询
        return CommonResult.success(orderService.list());
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/detail/{orderId}")
    public CommonResult<OmsOrder> detail(@PathVariable("orderId") Long orderId) {
        return CommonResult.success(orderService.getById(orderId));
    }

    @Operation(summary = "确认收货")
    @PostMapping("/confirm/{orderId}")
    public CommonResult<Boolean> confirm(@PathVariable("orderId") Long orderId) {
        OmsOrder order = new OmsOrder();
        order.setId(orderId);
        order.setStatus(3); // 假设3为已完成
        return CommonResult.success(orderService.updateById(order));
    }

    @Operation(summary = "查询订单物流")
    @GetMapping("/logistics/{orderId}")
    public CommonResult<String> getLogistics(@PathVariable("orderId") Long orderId) {
        // TODO: 对接物流查询接口
        return CommonResult.success("物流信息...");
    }
}