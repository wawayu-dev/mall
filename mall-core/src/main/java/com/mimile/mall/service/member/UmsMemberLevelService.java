package com.mimile.mall.service.member;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.member.UmsMemberLevel;

public interface UmsMemberLevelService extends IService<UmsMemberLevel> {
    
    /**
     * 获取默认会员等级
     * @return 默认会员等级
     */
    UmsMemberLevel getDefaultLevel();
    
    /**
     * 根据成长值计算对应的会员等级
     * @param growthPoint 用户的成长值
     * @return 对应的会员等级
     */
    UmsMemberLevel calculateLevel(Integer growthPoint);
}
