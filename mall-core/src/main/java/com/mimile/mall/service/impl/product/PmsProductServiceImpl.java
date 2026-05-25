package com.mimile.mall.service.impl.product;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.mapper.product.PmsProductMapper;
import com.mimile.mall.service.product.PmsProductService;
import org.springframework.stereotype.Service;

@Service
public class PmsProductServiceImpl extends ServiceImpl<PmsProductMapper, PmsProduct> implements PmsProductService {
}