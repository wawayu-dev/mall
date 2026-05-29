package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.marketing.SmsGameConfig;
import com.mimile.mall.mapper.marketing.SmsGameConfigMapper;
import com.mimile.mall.service.marketing.SmsGameConfigService;
import org.springframework.stereotype.Service;

@Service
public class SmsGameConfigServiceImpl extends ServiceImpl<SmsGameConfigMapper, SmsGameConfig> implements SmsGameConfigService {
}
