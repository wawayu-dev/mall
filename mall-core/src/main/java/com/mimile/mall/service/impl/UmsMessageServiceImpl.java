package com.mimile.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.UmsMessage;
import com.mimile.mall.mapper.UmsMessageMapper;
import com.mimile.mall.service.UmsMessageService;
import org.springframework.stereotype.Service;

@Service
public class UmsMessageServiceImpl extends ServiceImpl<UmsMessageMapper, UmsMessage> implements UmsMessageService {
}