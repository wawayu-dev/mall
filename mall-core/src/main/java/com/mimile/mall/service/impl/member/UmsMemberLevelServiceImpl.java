package com.mimile.mall.service.impl.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.member.UmsMemberLevel;
import com.mimile.mall.mapper.member.UmsMemberLevelMapper;
import com.mimile.mall.service.member.UmsMemberLevelService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UmsMemberLevelServiceImpl extends ServiceImpl<UmsMemberLevelMapper, UmsMemberLevel> implements UmsMemberLevelService {

    @Override
    public UmsMemberLevel getDefaultLevel() {
        return this.getOne(new LambdaQueryWrapper<UmsMemberLevel>()
                .eq(UmsMemberLevel::getDefaultStatus, 1)
                .last("LIMIT 1"));
    }

    @Override
    public UmsMemberLevel calculateLevel(Integer growthPoint) {
        if (growthPoint == null) {
            growthPoint = 0;
        }
        
        // 查询所有等级并按成长值要求降序排列
        List<UmsMemberLevel> levels = this.list(new LambdaQueryWrapper<UmsMemberLevel>()
                .orderByDesc(UmsMemberLevel::getGrowthPoint));
                
        for (UmsMemberLevel level : levels) {
            if (growthPoint >= level.getGrowthPoint()) {
                return level;
            }
        }
        
        // 如果没有匹配的（比如积分小于最低等级），返回默认等级
        return getDefaultLevel();
    }
}
