package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.marketing.SmsGroupActivity;
import java.util.List;

public interface SmsGroupActivityService extends IService<SmsGroupActivity> {
    List<SmsGroupActivity> getActiveActivities();
    boolean joinActivity(Long activityId, Long memberId);
}
