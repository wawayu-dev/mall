package com.mimile.mall.service.impl.order;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.order.OmsOrderItem;
import com.mimile.mall.mapper.order.OmsOrderItemMapper;
import com.mimile.mall.service.order.OmsOrderItemService;
import org.springframework.stereotype.Service;

@Service
public class OmsOrderItemServiceImpl extends ServiceImpl<OmsOrderItemMapper, OmsOrderItem> implements OmsOrderItemService {
}