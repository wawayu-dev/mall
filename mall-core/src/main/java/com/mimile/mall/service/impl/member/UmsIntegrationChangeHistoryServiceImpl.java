package com.mimile.mall.service.impl.member;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.member.UmsIntegrationChangeHistory;
import com.mimile.mall.mapper.member.UmsIntegrationChangeHistoryMapper;
import com.mimile.mall.service.member.UmsIntegrationChangeHistoryService;
import org.springframework.stereotype.Service;

@Service
public class UmsIntegrationChangeHistoryServiceImpl extends ServiceImpl<UmsIntegrationChangeHistoryMapper, UmsIntegrationChangeHistory> implements UmsIntegrationChangeHistoryService {
}