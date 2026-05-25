package com.mimile.mall.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.mapper.product.PmsProductMapper;
import com.mimile.mall.service.product.PmsProductService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PmsProductServiceImpl extends ServiceImpl<PmsProductMapper, PmsProduct> implements PmsProductService {

    private <T> CommonPage<T> restPage(com.baomidou.mybatisplus.core.metadata.IPage<T> pageInfo) {
        CommonPage<T> result = new CommonPage<T>();
        result.setTotalPage((int) pageInfo.getPages());
        result.setPageNum((int) pageInfo.getCurrent());
        result.setPageSize((int) pageInfo.getSize());
        result.setTotal(pageInfo.getTotal());
        result.setList(pageInfo.getRecords());
        return result;
    }

    @Override
    public CommonPage<PmsProduct> search(String keyword, Long categoryId, Integer sort, Integer pageNum, Integer pageSize) {
        Page<PmsProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProduct::getPublishStatus, 1);
        if (StringUtils.hasText(keyword)) {
            wrapper.like(PmsProduct::getName, keyword);
        }
        if (categoryId != null) {
            wrapper.eq(PmsProduct::getCategoryId, categoryId);
        }
        // 排序逻辑：0->按默认；1->按新品；2->按销量；3->价格从低到高；4->价格从高到低
        if (sort != null) {
            if (sort == 1) {
                wrapper.orderByDesc(PmsProduct::getId);
            } else if (sort == 2) {
                wrapper.orderByDesc(PmsProduct::getSale);
            } else if (sort == 3) {
                wrapper.orderByAsc(PmsProduct::getPrice);
            } else if (sort == 4) {
                wrapper.orderByDesc(PmsProduct::getPrice);
            } else {
                wrapper.orderByDesc(PmsProduct::getId); // 默认按id倒序
            }
        }
        
        return restPage(baseMapper.selectPage(page, wrapper));
    }

    @Override
    public CommonPage<PmsProduct> listNew(Integer pageNum, Integer pageSize) {
        Page<PmsProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProduct::getPublishStatus, 1)
               .eq(PmsProduct::getNewStatus, 1)
               .orderByDesc(PmsProduct::getCreateTime);
        return restPage(baseMapper.selectPage(page, wrapper));
    }

    @Override
    public CommonPage<PmsProduct> listPromotion(Integer pageNum, Integer pageSize) {
        Page<PmsProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProduct::getPublishStatus, 1)
               .eq(PmsProduct::getRecommandStatus, 1) // 暂时用推荐状态作为特卖
               .orderByDesc(PmsProduct::getUpdateTime);
        return restPage(baseMapper.selectPage(page, wrapper));
    }

    @Override
    public CommonPage<PmsProduct> listHot(Integer pageNum, Integer pageSize) {
        Page<PmsProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PmsProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsProduct::getPublishStatus, 1)
               .orderByDesc(PmsProduct::getSale);
        return restPage(baseMapper.selectPage(page, wrapper));
    }

    @Override
    public PmsProduct getProductDetail(Long id) {
        return baseMapper.selectById(id);
    }
}
