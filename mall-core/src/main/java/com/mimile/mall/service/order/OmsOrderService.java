package com.mimile.mall.service.order;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.order.OmsOrder;

import java.util.List;

public interface OmsOrderService extends IService<OmsOrder> {
    
    /**
     * 获取用户订单列表
     * @param memberId 用户ID
     * @param status 订单状态：-1->全部；0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 订单列表（包含商品项）
     */
    List<OmsOrder> list(Long memberId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 获取订单详情（包含商品项）
     * @param orderId 订单ID
     * @param memberId 用户ID
     * @return 订单详情
     */
    OmsOrder detail(Long orderId, Long memberId);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @param memberId 用户ID
     */
    void cancelOrder(Long orderId, Long memberId);

    /**
     * 删除订单
     * @param orderId 订单ID
     * @param memberId 用户ID
     */
    void deleteOrder(Long orderId, Long memberId);

    /**
     * 确认收货
     * @param orderId 订单ID
     * @param memberId 用户ID
     */
    void confirmReceive(Long orderId, Long memberId);

    /**
     * 查询物流信息 (Mock)
     * @param orderId 订单ID
     * @param memberId 用户ID
     * @return 物流信息
     */
    Object getLogistics(Long orderId, Long memberId);
}