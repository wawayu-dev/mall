package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.marketing.SmsFlashPromotion;
import java.util.List;

public interface SmsFlashPromotionService extends IService<SmsFlashPromotion> {
    List<SmsFlashPromotion> getActivePromotions();
    boolean doSecKill(Long promotionId, Long memberId);
}
