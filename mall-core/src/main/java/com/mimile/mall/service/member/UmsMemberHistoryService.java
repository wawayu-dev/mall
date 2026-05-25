package com.mimile.mall.service.member;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.member.UmsMemberHistory;

import java.util.List;

public interface UmsMemberHistoryService extends IService<UmsMemberHistory> {
    
    /**
     * 添加浏览记录（如果记录存在则更新时间，并自动清理早期记录，最多保留100条）
     */
    void add(UmsMemberHistory history);

    /**
     * 获取用户浏览记录列表
     */
    List<UmsMemberHistory> list(Long memberId, Integer pageNum, Integer pageSize);

    /**
     * 清空用户浏览记录
     */
    void clear(Long memberId);
    
    /**
     * 删除指定浏览记录
     */
    void delete(List<Long> ids, Long memberId);
}
