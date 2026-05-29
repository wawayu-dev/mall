package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.common.api.GameDrawResultDTO;
import com.mimile.mall.entity.marketing.SmsGameRecord;

public interface SmsGameRecordService extends IService<SmsGameRecord> {
    
    /**
     * 抽奖逻辑
     * @param memberId 会员ID
     * @param gameType 游戏类型：1-摇一摇，2-刮刮卡，3-砸金蛋
     * @return 抽奖结果
     */
    GameDrawResultDTO drawPrize(Long memberId, Integer gameType);
}
