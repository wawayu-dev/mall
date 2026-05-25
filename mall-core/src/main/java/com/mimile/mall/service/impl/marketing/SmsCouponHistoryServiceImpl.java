package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.marketing.SmsCouponHistory;
import com.mimile.mall.mapper.marketing.SmsCouponHistoryMapper;
import com.mimile.mall.service.marketing.SmsCouponHistoryService;
import org.springframework.stereotype.Service;

@Service
public class SmsCouponHistoryServiceImpl extends ServiceImpl<SmsCouponHistoryMapper, SmsCouponHistory> implements SmsCouponHistoryService {
}