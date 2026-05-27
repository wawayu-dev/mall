package com.mimile.mall.service.impl.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.marketing.SmsMemberPrivilegeProduct;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.mapper.marketing.SmsMemberPrivilegeProductMapper;
import com.mimile.mall.mapper.product.PmsProductMapper;
import com.mimile.mall.service.marketing.SmsMemberPrivilegeProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SmsMemberPrivilegeProductServiceImpl extends ServiceImpl<SmsMemberPrivilegeProductMapper, SmsMemberPrivilegeProduct> implements SmsMemberPrivilegeProductService {

    @Autowired
    private PmsProductMapper productMapper;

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
    public CommonPage<SmsMemberPrivilegeProduct> listPrivilegeProducts(Long memberLevelId, Integer pageNum, Integer pageSize) {
        Page<SmsMemberPrivilegeProduct> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsMemberPrivilegeProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsMemberPrivilegeProduct::getStatus, 1);
        
        // 如果需要，可以加上 memberLevelId 过滤
        // wrapper.le(SmsMemberPrivilegeProduct::getMemberLevelId, memberLevelId); // 假设等级ID越小越高，或者具体匹配
        
        Page<SmsMemberPrivilegeProduct> resultPage = this.page(page, wrapper);
        if (resultPage.getRecords() != null) {
            for (SmsMemberPrivilegeProduct record : resultPage.getRecords()) {
                PmsProduct product = productMapper.selectById(record.getProductId());
                if (product != null) {
                    record.setProductName(product.getName());
                    record.setProductPic(product.getPic());
                }
            }
        }
        
        return restPage(resultPage);
    }
}
