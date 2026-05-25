package com.mimile.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.SmsCouponHistory;
import com.mimile.mall.mapper.SmsCouponHistoryMapper;
import com.mimile.mall.service.SmsCouponHistoryService;
import org.springframework.stereotype.Service;

@Service
public class SmsCouponHistoryServiceImpl extends ServiceImpl<SmsCouponHistoryMapper, SmsCouponHistory> implements SmsCouponHistoryService {
}