package com.mimile.mall.service.impl.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.order.OmsOrder;
import com.mimile.mall.entity.order.OmsOrderItem;
import com.mimile.mall.mapper.order.OmsOrderMapper;
import com.mimile.mall.service.order.OmsOrderItemService;
import com.mimile.mall.service.order.OmsOrderService;
import com.mimile.mall.service.order.OmsCartItemService;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.member.UmsGiftCardService;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsGiftCard;
import com.mimile.mall.entity.order.OmsCartItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OmsOrderServiceImpl extends ServiceImpl<OmsOrderMapper, OmsOrder> implements OmsOrderService {

    @Autowired
    private OmsOrderItemService orderItemService;

    @Autowired
    private UmsMemberService memberService;

    @Autowired
    private UmsGiftCardService giftCardService;
    
    @Autowired
    private OmsCartItemService cartItemService;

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
    @Transactional(rollbackFor = Exception.class)
    public OmsOrder generateOrder(Long memberId, List<Long> cartItemIds) {
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            throw new RuntimeException("购物车中没有选中的商品");
        }

        // 1. 查询购物车商品
        List<OmsCartItem> cartItems = cartItemService.list(new LambdaQueryWrapper<OmsCartItem>()
                .eq(OmsCartItem::getMemberId, memberId)
                .in(OmsCartItem::getId, cartItemIds)
                .eq(OmsCartItem::getDeleteStatus, 0));

        if (cartItems.isEmpty()) {
            throw new RuntimeException("选中的购物车商品不存在或已被删除");
        }

        // 2. 计算总价
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OmsCartItem item : cartItems) {
            BigDecimal itemTotal = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        // 3. 创建订单
        OmsOrder order = new OmsOrder();
        order.setMemberId(memberId);
        order.setOrderSn(generateOrderSn());
        order.setCreateTime(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setStatus(0); // 待付款
        order.setPayType(0); // 未支付
        // 设置默认收货人信息（实际应从收货地址表获取）
        order.setReceiverName("默认收货人");
        order.setReceiverPhone("13800138000");
        order.setReceiverProvince("四川省");
        order.setReceiverCity("成都市");
        order.setReceiverRegion("武侯区");
        order.setReceiverDetailAddress("默认地址");

        this.save(order);

        // 4. 创建订单商品项
        List<OmsOrderItem> orderItems = new ArrayList<>();
        for (OmsCartItem cartItem : cartItems) {
            OmsOrderItem orderItem = new OmsOrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderSn(order.getOrderSn());
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductPic(cartItem.getProductPic());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setProductPrice(cartItem.getPrice());
            orderItem.setProductQuantity(cartItem.getQuantity());
            orderItem.setRealAmount(cartItem.getPrice().multiply(new BigDecimal(cartItem.getQuantity())));
            orderItems.add(orderItem);
        }
        orderItemService.saveBatch(orderItems);

        // 5. 删除购物车商品
        cartItemService.delete(cartItemIds, memberId);

        order.setOrderItemList(orderItems);
        return order;
    }

    private String generateOrderSn() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + String.format("%04d", (int)(Math.random() * 10000));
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
    public void updateDeliveryMethod(Long orderId, Long memberId, String deliveryCompany) {
        OmsOrder order = this.getOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getMemberId, memberId));
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("只能在待付款状态下修改配送方式");
        }
        order.setDeliveryCompany(deliveryCompany);
        this.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId, Long memberId, Integer payType, String extParam) {
        OmsOrder order = this.getOne(new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getId, orderId)
                .eq(OmsOrder::getMemberId, memberId));
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态不正确，无法支付");
        }
        
        // payType: 1->平台余额支付；2->礼品卡支付；3->支付宝；4->微信支付；5->银联支付；6->货到付款
        if (payType == 1) {
            UmsMember member = memberService.getById(memberId);
            if (member.getBalance().compareTo(order.getPayAmount()) < 0) {
                throw new RuntimeException("余额不足");
            }
            member.setBalance(member.getBalance().subtract(order.getPayAmount()));
            memberService.updateById(member);
        } else if (payType == 2) {
            if (extParam == null || extParam.isEmpty()) {
                throw new RuntimeException("请提供礼品卡号");
            }
            UmsGiftCard giftCard = giftCardService.getOne(new LambdaQueryWrapper<UmsGiftCard>()
                    .eq(UmsGiftCard::getCardNo, extParam)
                    .eq(UmsGiftCard::getMemberId, memberId));
            if (giftCard == null) {
                throw new RuntimeException("未找到该礼品卡");
            }
            if (giftCard.getBalance().compareTo(order.getPayAmount()) < 0) {
                throw new RuntimeException("礼品卡余额不足");
            }
            giftCard.setBalance(giftCard.getBalance().subtract(order.getPayAmount()));
            giftCardService.updateById(giftCard);
        }
        
        order.setPayType(payType);
        if (payType == 6) {
            // 货到付款不设置支付时间
        } else {
            order.setPaymentTime(LocalDateTime.now());
        }
        order.setStatus(1); // 1->待发货
        this.updateById(order);
    }

    @Override
    public void shipOrder(Long orderId, String deliveryCompany, String deliverySn) {
        OmsOrder order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("订单不是待发货状态");
        }
        order.setStatus(2); // 2->已发货(待收货)
        order.setDeliveryCompany(deliveryCompany);
        order.setDeliverySn(deliverySn);
        order.setDeliveryTime(LocalDateTime.now());
        this.updateById(order);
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