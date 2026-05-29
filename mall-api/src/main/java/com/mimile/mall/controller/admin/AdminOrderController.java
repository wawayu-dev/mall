package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.order.OmsOrder;
import com.mimile.mall.service.order.OmsOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.StringUtils;

@RestController
@Tag(name = "AdminOrderController", description = "后台管理-订单与物流管理")
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private OmsOrderService orderService;

    @Operation(summary = "获取订单列表")
    @GetMapping("/list")
    public CommonResult<CommonPage<OmsOrder>> getOrderList(@RequestParam(value = "orderSn", required = false) String orderSn,
                                                           @RequestParam(value = "status", required = false) Integer status,
                                                           @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                           @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<OmsOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(orderSn)) {
            wrapper.eq(OmsOrder::getOrderSn, orderSn);
        }
        if (status != null && status != -1) {
            wrapper.eq(OmsOrder::getStatus, status);
        }
        wrapper.orderByDesc(OmsOrder::getCreateTime);
        Page<OmsOrder> result = orderService.page(page, wrapper);
        return CommonResult.success(CommonPage.restPage(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @Operation(summary = "订单发货")
    @PostMapping("/deliver")
    public CommonResult<Boolean> deliver(@RequestParam("id") Long id,
                                         @RequestParam("deliveryCompany") String deliveryCompany,
                                         @RequestParam("deliverySn") String deliverySn) {
        orderService.shipOrder(id, deliveryCompany, deliverySn);
        return CommonResult.success(true);
    }

    @Operation(summary = "退款与售后处理")
    @PostMapping("/refund")
    public CommonResult<Boolean> refund(@RequestParam("id") Long id) {
        OmsOrder order = orderService.getById(id);
        if (order == null) {
            return CommonResult.failed("订单不存在");
        }
        // 模拟退款逻辑：状态修改为 4->已关闭
        order.setStatus(4);
        boolean result = orderService.updateById(order);
        return CommonResult.success(result);
    }
}
