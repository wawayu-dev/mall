package com.mimile.mall.service.member;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.member.UmsMessage;
import java.util.List;

public interface UmsMessageService extends IService<UmsMessage> {
    
    /**
     * 获取站内信列表
     */
    List<UmsMessage> listMessages(Long memberId, Integer readStatus, Integer pageNum, Integer pageSize);
    
    /**
     * 发送站内信
     */
    void addMessage(UmsMessage message);
    
    /**
     * 标记为已读
     */
    boolean markAsRead(Long messageId, Long memberId);
    
    /**
     * 删除站内信
     */
    boolean deleteMessage(Long messageId, Long memberId);
}