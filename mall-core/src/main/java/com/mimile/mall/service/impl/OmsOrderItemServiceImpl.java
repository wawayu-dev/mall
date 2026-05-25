package com.mimile.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.OmsOrderItem;
import com.mimile.mall.mapper.OmsOrderItemMapper;
import com.mimile.mall.service.OmsOrderItemService;
import org.springframework.stereotype.Service;

@Service
public class OmsOrderItemServiceImpl extends ServiceImpl<OmsOrderItemMapper, OmsOrderItem> implements OmsOrderItemService {
}