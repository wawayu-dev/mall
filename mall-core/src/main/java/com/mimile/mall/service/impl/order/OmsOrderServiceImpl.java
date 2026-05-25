package com.mimile.mall.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.order.OmsOrder;
import com.mimile.mall.entity.order.OmsOrderItem;
import com.mimile.mall.mapper.order.OmsOrderMapper;
import com.mimile.mall.service.order.OmsOrderItemService;
import com.mimile.mall.service.order.OmsOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OmsOrderServiceImpl extends ServiceImpl<OmsOrderMapper, OmsOrder> implements OmsOrderService {

    @Autowired
    private OmsOrderItemService orderItemService;

    @Override
    public List<OmsOrder> list(Long memberId, Integer status, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getMemberId, memberId);
        // -1 表示查询全部订单
        if (status != null && status != -1) {
            wrapper.eq(OmsOrder::getStatus, status);
        }
        wrapper.orderByDesc(OmsOrder::getCreateTime);

        Page<OmsOrder> page = new Page<>(pageNum, pageSize);
        Page<OmsOrder> result = this.page(page, wrapper);

        List<OmsOrder> orderList = result.getRecords();
        if (orderList != null && !orderList.isEmpty()) {
            // 获取所有订单的商品项
            List<Long> orderIds = orderList.stream().map(OmsOrder::getId).collect(Collectors.toList());
            List<OmsOrderItem> allItems = orderItemService.list(new LambdaQueryWrapper<OmsOrderItem>()
                    .in(OmsOrderItem::getOrderId, orderIds));

            // 将商品项按订单分组并设置到订单对象中
            for (OmsOrder order : orderList) {
                List<OmsOrderItem> items = allItems.stream()
                        .filter(item -> item.getOrderId().equals(order.getId()))
                        .collect(Collectors.toList());
                order.setOrderItemList(items);
            }
        }
        return orderList;
    }

    @Override
    public OmsOrder detail(Long orderId, Long memberId) {
        OmsOrder order = this.getOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getMemberId, memberId));
        if (order != null) {
            List<OmsOrderItem> items = orderItemService.list(new LambdaQueryWrapper<OmsOrderItem>()
                    .eq(OmsOrderItem::getOrderId, orderId));
            order.setOrderItemList(items);
        }
        return order;
    }

    @Override
    public void cancelOrder(Long orderId, Long memberId) {
        OmsOrder order = this.getOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getMemberId, memberId)
                .eq(OmsOrder::getStatus, 0)); // 只有待付款的订单可以取消
        if (order != null) {
            order.setStatus(4); // 4->已关闭
            this.updateById(order);
        }
    }

    @Override
    public void deleteOrder(Long orderId, Long memberId) {
        OmsOrder order = this.getOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getMemberId, memberId));
        if (order != null) {
            // 只有已完成或已关闭的订单可以被删除（即逻辑上的用户端删除）
            if (order.getStatus() == 3 || order.getStatus() == 4) {
                // 真实场景可能是软删除，这里为了演示直接硬删除
                this.removeById(orderId);
                orderItemService.remove(new LambdaQueryWrapper<OmsOrderItem>().eq(OmsOrderItem::getOrderId, orderId));
            } else {
                throw new RuntimeException("该订单状态无法删除");
            }
        }
    }

    @Override
    public void confirmReceive(Long orderId, Long memberId) {
        OmsOrder order = this.getOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getMemberId, memberId)
                .eq(OmsOrder::getStatus, 2)); // 2->已发货
        if (order != null) {
            order.setStatus(3); // 3->已完成
            order.setReceiveTime(LocalDateTime.now());
            this.updateById(order);
        } else {
            throw new RuntimeException("订单不存在或状态不正确，无法确认收货");
        }
    }

    @Override
    public Object getLogistics(Long orderId, Long memberId) {
        OmsOrder order = this.getOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getMemberId, memberId));
        if (order != null && (order.getStatus() == 2 || order.getStatus() == 3)) {
            // Mock 物流数据
            Map<String, Object> logisticsInfo = new HashMap<>();
            logisticsInfo.put("deliveryCompany", order.getDeliveryCompany() != null ? order.getDeliveryCompany() : "顺丰快递");
            logisticsInfo.put("deliverySn", order.getDeliverySn() != null ? order.getDeliverySn() : "SF1234567890");
            
            List<Map<String, String>> tracks = new ArrayList<>();
            Map<String, String> track1 = new HashMap<>();
            track1.put("time", "2024-05-25 10:00:00");
            track1.put("status", "【深圳市】已签收，感谢使用顺丰，期待再次为您服务");
            Map<String, String> track2 = new HashMap<>();
            track2.put("time", "2024-05-25 08:00:00");
            track2.put("status", "【深圳市】南山科技园派件员 正在为您派件");
            Map<String, String> track3 = new HashMap<>();
            track3.put("time", "2024-05-24 20:00:00");
            track3.put("status", "【广州市】已发往 深圳转运中心");
            tracks.add(track1);
            tracks.add(track2);
            tracks.add(track3);
            
            logisticsInfo.put("tracks", tracks);
            return logisticsInfo;
        } else {
            throw new RuntimeException("订单暂无物流信息");
        }
    }
}