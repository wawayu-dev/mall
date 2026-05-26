package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.marketing.SmsGroupActivity;
import com.mimile.mall.mapper.marketing.SmsGroupActivityMapper;
import com.mimile.mall.service.marketing.SmsGroupActivityService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SmsGroupActivityServiceImpl extends ServiceImpl<SmsGroupActivityMapper, SmsGroupActivity> implements SmsGroupActivityService {

    @Override
    public List<SmsGroupActivity> getActiveActivities() {
        return this.list(new LambdaQueryWrapper<SmsGroupActivity>()
                .eq(SmsGroupActivity::getStatus, 1)
                .le(SmsGroupActivity::getStartTime, LocalDateTime.now())
                .ge(SmsGroupActivity::getEndTime, LocalDateTime.now()));
    }

    @Override
    public boolean joinActivity(Long activityId, Long memberId) {
        // Simple logic for join activity
        SmsGroupActivity activity = this.getById(activityId);
        if (activity != null && activity.getStatus() == 1) {
            // Check if member already joined, increment count, etc.
            // For now, we just simulate successful join
            activity.setMemberCount(activity.getMemberCount() + 1);
            return this.updateById(activity);
        }
        return false;
    }
}
