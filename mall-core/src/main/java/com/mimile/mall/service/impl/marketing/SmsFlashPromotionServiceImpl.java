package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.marketing.SmsFlashPromotion;
import com.mimile.mall.mapper.marketing.SmsFlashPromotionMapper;
import com.mimile.mall.service.marketing.SmsFlashPromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SmsFlashPromotionServiceImpl extends ServiceImpl<SmsFlashPromotionMapper, SmsFlashPromotion> implements SmsFlashPromotionService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public List<SmsFlashPromotion> getActivePromotions() {
        return this.list(new LambdaQueryWrapper<SmsFlashPromotion>()
                .eq(SmsFlashPromotion::getStatus, 1)
                .le(SmsFlashPromotion::getStartTime, LocalDateTime.now())
                .ge(SmsFlashPromotion::getEndTime, LocalDateTime.now()));
    }

    @Override
    public boolean doSecKill(Long promotionId, Long memberId) {
        String key = "seckill:stock:" + promotionId;
        String userKey = "seckill:user:" + promotionId + ":" + memberId;

        // Initialize stock in Redis if not present
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            SmsFlashPromotion promotion = this.getById(promotionId);
            if (promotion != null) {
                redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(promotion.getStock()));
            } else {
                return false;
            }
        }

        // Check if user already participated
        Boolean hasParticipated = redisTemplate.opsForValue().setIfAbsent(userKey, "1");
        if (Boolean.FALSE.equals(hasParticipated)) {
            return false; // User already bought
        }

        // Decrement stock in redis
        Long stock = redisTemplate.opsForValue().decrement(key);
        if (stock != null && stock >= 0) {
            // Update db stock async (omitted for brevity)
            SmsFlashPromotion promotion = this.getById(promotionId);
            if(promotion != null && promotion.getStock() > 0) {
                promotion.setStock(promotion.getStock() - 1);
                this.updateById(promotion);
            }
            return true;
        } else {
            // Restore user flag
            redisTemplate.delete(userKey);
            return false;
        }
    }
}
