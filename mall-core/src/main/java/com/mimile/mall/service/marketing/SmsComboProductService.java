package com.mimile.mall.service.marketing;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.marketing.SmsComboProduct;
import java.util.List;
import java.math.BigDecimal;

public interface SmsComboProductService extends IService<SmsComboProduct> {
    List<SmsComboProduct> getActiveCombos();
    BigDecimal calculateComboPrice(Long comboId);
}
