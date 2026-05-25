package com.mimile.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.SmsCoupon;
import com.mimile.mall.mapper.SmsCouponMapper;
import com.mimile.mall.service.SmsCouponService;
import org.springframework.stereotype.Service;

@Service
public class SmsCouponServiceImpl extends ServiceImpl<SmsCouponMapper, SmsCoupon> implements SmsCouponService {
}