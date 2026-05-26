package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.marketing.SmsFullReductionGift;
import com.mimile.mall.mapper.marketing.SmsFullReductionGiftMapper;
import com.mimile.mall.service.marketing.SmsFullReductionGiftService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SmsFullReductionGiftServiceImpl extends ServiceImpl<SmsFullReductionGiftMapper, SmsFullReductionGift> implements SmsFullReductionGiftService {

    @Override
    public List<SmsFullReductionGift> getActiveGifts() {
        return this.list(new LambdaQueryWrapper<SmsFullReductionGift>()
                .eq(SmsFullReductionGift::getStatus, 1)
                .le(SmsFullReductionGift::getStartTime, LocalDateTime.now())
                .ge(SmsFullReductionGift::getEndTime, LocalDateTime.now()));
    }

    @Override
    public SmsFullReductionGift calculateGift(BigDecimal orderAmount) {
        List<SmsFullReductionGift> activeGifts = this.getActiveGifts();
        SmsFullReductionGift bestGift = null;
        for (SmsFullReductionGift gift : activeGifts) {
            if (orderAmount.compareTo(gift.getFullAmount()) >= 0) {
                if (bestGift == null || gift.getFullAmount().compareTo(bestGift.getFullAmount()) > 0) {
                    bestGift = gift;
                }
            }
        }
        return bestGift;
    }
}
