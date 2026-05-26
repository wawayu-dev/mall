package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.marketing.SmsComboProduct;
import com.mimile.mall.mapper.marketing.SmsComboProductMapper;
import com.mimile.mall.service.marketing.SmsComboProductService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SmsComboProductServiceImpl extends ServiceImpl<SmsComboProductMapper, SmsComboProduct> implements SmsComboProductService {

    @Override
    public List<SmsComboProduct> getActiveCombos() {
        return this.list(new LambdaQueryWrapper<SmsComboProduct>()
                .eq(SmsComboProduct::getStatus, 1));
    }

    @Override
    public BigDecimal calculateComboPrice(Long comboId) {
        SmsComboProduct combo = this.getById(comboId);
        if (combo != null && combo.getStatus() == 1) {
            return combo.getComboPrice();
        }
        return BigDecimal.ZERO;
    }
}
