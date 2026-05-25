package com.mimile.mall.service.impl.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.member.UmsMessage;
import com.mimile.mall.mapper.member.UmsMessageMapper;
import com.mimile.mall.service.member.UmsMessageService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UmsMessageServiceImpl extends ServiceImpl<UmsMessageMapper, UmsMessage> implements UmsMessageService {

    @Override
    public List<UmsMessage> listMessages(Long memberId, Integer readStatus, Integer pageNum, Integer pageSize) {
        Page<UmsMessage> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UmsMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsMessage::getMemberId, memberId);
        if (readStatus != null) {
            wrapper.eq(UmsMessage::getReadStatus, readStatus);
        }
        wrapper.orderByDesc(UmsMessage::getCreateTime);
        return this.page(page, wrapper).getRecords();
    }

    @Override
    public void addMessage(UmsMessage message) {
        message.setCreateTime(LocalDateTime.now());
        if (message.getReadStatus() == null) {
            message.setReadStatus(0); // 默认未读
        }
        this.save(message);
    }

    @Override
    public boolean markAsRead(Long messageId, Long memberId) {
        LambdaQueryWrapper<UmsMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsMessage::getId, messageId).eq(UmsMessage::getMemberId, memberId);
        UmsMessage message = new UmsMessage();
        message.setReadStatus(1);
        return this.update(message, wrapper);
    }

    @Override
    public boolean deleteMessage(Long messageId, Long memberId) {
        LambdaQueryWrapper<UmsMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UmsMessage::getId, messageId).eq(UmsMessage::getMemberId, memberId);
        return this.remove(wrapper);
    }
}