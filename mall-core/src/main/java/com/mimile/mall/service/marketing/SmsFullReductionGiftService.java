package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.marketing.SmsFullReductionGift;
import java.util.List;
import java.math.BigDecimal;

public interface SmsFullReductionGiftService extends IService<SmsFullReductionGift> {
    List<SmsFullReductionGift> getActiveGifts();
    SmsFullReductionGift calculateGift(BigDecimal orderAmount);
}
