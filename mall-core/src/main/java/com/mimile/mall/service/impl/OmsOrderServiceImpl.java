package com.mimile.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.OmsOrder;
import com.mimile.mall.mapper.OmsOrderMapper;
import com.mimile.mall.service.OmsOrderService;
import org.springframework.stereotype.Service;

@Service
public class OmsOrderServiceImpl extends ServiceImpl<OmsOrderMapper, OmsOrder> implements OmsOrderService {
}