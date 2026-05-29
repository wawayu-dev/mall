package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.common.api.GameDrawResultDTO;
import com.mimile.mall.entity.marketing.SmsGameConfig;
import com.mimile.mall.entity.marketing.SmsGameRecord;
import com.mimile.mall.entity.member.UmsIntegrationChangeHistory;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.mapper.marketing.SmsGameRecordMapper;
import com.mimile.mall.service.marketing.SmsGameConfigService;
import com.mimile.mall.service.marketing.SmsGameRecordService;
import com.mimile.mall.service.member.UmsIntegrationChangeHistoryService;
import com.mimile.mall.service.member.UmsMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class SmsGameRecordServiceImpl extends ServiceImpl<SmsGameRecordMapper, SmsGameRecord> implements SmsGameRecordService {

    @Autowired
    private SmsGameConfigService gameConfigService;
    
    @Autowired
    private UmsMemberService memberService;
    
    @Autowired
    private UmsIntegrationChangeHistoryService integrationHistoryService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GameDrawResultDTO drawPrize(Long memberId, Integer gameType) {
        GameDrawResultDTO result = new GameDrawResultDTO();
        result.setIsWin(false);

        // 1. 摇一摇（gameType=1）限用一次
        if (gameType == 1) {
            long count = this.count(new LambdaQueryWrapper<SmsGameRecord>()
                    .eq(SmsGameRecord::getMemberId, memberId)
                    .eq(SmsGameRecord::getGameType, 1));
            if (count > 0) {
                result.setMessage("您已经参与过摇一摇抽奖，限用一次！");
                return result;
            }
        }

        // 2. 获取该游戏类型的配置
        List<SmsGameConfig> configs = gameConfigService.list(new LambdaQueryWrapper<SmsGameConfig>()
                .eq(SmsGameConfig::getGameType, gameType)
                .eq(SmsGameConfig::getStatus, 1)
                .gt(SmsGameConfig::getRemainStock, 0));

        if (configs == null || configs.isEmpty()) {
            result.setMessage("活动未开启或奖品已抽完");
            return result;
        }

        // 3. 计算抽奖结果 (简单的轮盘赌算法)
        double randomVal = new Random().nextDouble() * 100; // 0.0 - 100.0
        double currentProb = 0.0;
        SmsGameConfig winConfig = null;

        for (SmsGameConfig config : configs) {
            currentProb += config.getProbability();
            if (randomVal <= currentProb) {
                winConfig = config;
                break;
            }
        }

        // 4. 发放奖品及记录
        if (winConfig != null) {
            // 扣减库存
            winConfig.setRemainStock(winConfig.getRemainStock() - 1);
            gameConfigService.updateById(winConfig);

            // 记录抽奖结果
            SmsGameRecord record = new SmsGameRecord();
            record.setMemberId(memberId);
            record.setGameType(gameType);
            record.setPrizeType(winConfig.getPrizeType());
            record.setPrizeName(winConfig.getPrizeName());
            record.setCreateTime(LocalDateTime.now());
            this.save(record);
            
            // 发放积分奖品联动
            if (winConfig.getPrizeType() == 2 && winConfig.getPrizeValue() != null) {
                try {
                    int points = Integer.parseInt(winConfig.getPrizeValue());
                    UmsMember member = memberService.getById(memberId);
                    if (member != null) {
                        member.setIntegration(member.getIntegration() + points);
                        member.setHistoryIntegration(member.getHistoryIntegration() + points);
                        memberService.updateById(member);
                        
                        UmsIntegrationChangeHistory history = new UmsIntegrationChangeHistory();
                        history.setMemberId(memberId);
                        history.setChangeType(0); // 增加
                        history.setChangeCount(points);
                        history.setOperateMan("system");
                        history.setOperateNote("参与推广小游戏获得积分：" + winConfig.getPrizeName());
                        history.setSourceType(2); // 系统赠送
                        history.setCreateTime(LocalDateTime.now());
                        integrationHistoryService.save(history);
                    }
                } catch (NumberFormatException e) {
                    // 忽略积分解析异常
                }
            }

            result.setIsWin(true);
            result.setPrizeType(winConfig.getPrizeType());
            result.setPrizeName(winConfig.getPrizeName());
            result.setPrizeValue(winConfig.getPrizeValue());
            result.setMessage("恭喜您获得了：" + winConfig.getPrizeName());
        } else {
            // 未中奖，但对于非摇一摇游戏可能需要记录（可选），这里仅记录中奖
            result.setMessage("很遗憾，未中奖");
        }

        return result;
    }
}
