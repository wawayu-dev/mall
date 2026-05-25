package com.mimile.mall.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.product.PmsProductCategory;
import com.mimile.mall.mapper.product.PmsProductCategoryMapper;
import com.mimile.mall.service.product.PmsProductCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PmsProductCategoryServiceImpl extends ServiceImpl<PmsProductCategoryMapper, PmsProductCategory> implements PmsProductCategoryService {

    @Override
    public List<Map<String, Object>> listWithTree() {
        // 1. 查出所有分类
        List<PmsProductCategory> entities = baseMapper.selectList(new LambdaQueryWrapper<PmsProductCategory>()
                .eq(PmsProductCategory::getShowStatus, 1)
                .orderByAsc(PmsProductCategory::getSort));

        // 2. 组装成树形结构
        return entities.stream()
                .filter(category -> category.getParentId() == 0)
                .map(menu -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", menu.getId());
                    map.put("name", menu.getName());
                    map.put("icon", menu.getIcon());
                    map.put("level", menu.getLevel());
                    map.put("children", getChildrens(menu, entities));
                    return map;
                })
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> getChildrens(PmsProductCategory root, List<PmsProductCategory> all) {
        return all.stream()
                .filter(category -> category.getParentId().equals(root.getId()))
                .map(category -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", category.getId());
                    map.put("name", category.getName());
                    map.put("icon", category.getIcon());
                    map.put("level", category.getLevel());
                    map.put("children", getChildrens(category, all));
                    return map;
                })
                .collect(Collectors.toList());
    }
}
