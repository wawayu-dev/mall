package com.mimile.mall.service.impl.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.member.UmsMemberHistory;
import com.mimile.mall.mapper.member.UmsMemberHistoryMapper;
import com.mimile.mall.service.member.UmsMemberHistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UmsMemberHistoryServiceImpl extends ServiceImpl<UmsMemberHistoryMapper, UmsMemberHistory> implements UmsMemberHistoryService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(UmsMemberHistory history) {
        history.setCreateTime(LocalDateTime.now());
        
        // 1. 查询是否已经浏览过该商品
        UmsMemberHistory existHistory = this.getOne(new LambdaQueryWrapper<UmsMemberHistory>()
                .eq(UmsMemberHistory::getMemberId, history.getMemberId())
                .eq(UmsMemberHistory::getProductId, history.getProductId()));
                
        if (existHistory != null) {
            // 如果浏览过，只更新浏览时间和部分信息
            history.setId(existHistory.getId());
            this.updateById(history);
        } else {
            // 没有浏览过则新增
            this.save(history);
        }
        
        // 2. 自动清理：每个用户最多保留 100 条浏览记录
        LambdaQueryWrapper<UmsMemberHistory> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(UmsMemberHistory::getMemberId, history.getMemberId());
        long count = this.count(countWrapper);
        if (count > 100) {
            // 查出超过100条的那些早期记录并删除
            Page<UmsMemberHistory> page = new Page<>(2, 100);
            Page<UmsMemberHistory> historyPage = this.page(page, new LambdaQueryWrapper<UmsMemberHistory>()
                    .eq(UmsMemberHistory::getMemberId, history.getMemberId())
                    .orderByDesc(UmsMemberHistory::getCreateTime));
            
            if (historyPage.getRecords() != null && !historyPage.getRecords().isEmpty()) {
                List<Long> deleteIds = historyPage.getRecords().stream()
                        .map(UmsMemberHistory::getId)
                        .collect(Collectors.toList());
                this.removeByIds(deleteIds);
            }
        }
    }

    @Override
    public List<UmsMemberHistory> list(Long memberId, Integer pageNum, Integer pageSize) {
        Page<UmsMemberHistory> page = new Page<>(pageNum, pageSize);
        Page<UmsMemberHistory> result = this.page(page, new LambdaQueryWrapper<UmsMemberHistory>()
                .eq(UmsMemberHistory::getMemberId, memberId)
                .orderByDesc(UmsMemberHistory::getCreateTime));
        
        List<UmsMemberHistory> records = result.getRecords();
        // 如果浏览记录中没有商品详情，则需要查询商品表补充数据
        if (records != null && !records.isEmpty()) {
            for (UmsMemberHistory history : records) {
                if (history.getProductName() == null && history.getProductId() != null) {
                    com.mimile.mall.entity.product.PmsProduct product = 
                        com.mimile.mall.common.util.SpringContextUtil.getBean(com.mimile.mall.service.product.PmsProductService.class)
                            .getById(history.getProductId());
                    if (product != null) {
                        history.setProductName(product.getName());
                        history.setProductPic(product.getPic());
                        // PmsProduct 实体中没有 subTitle 字段，改用 description
                        history.setProductSubTitle(product.getDescription());
                        history.setProductPrice(product.getPrice());
                    }
                }
            }
        }
        return records;
    }

    @Override
    public void clear(Long memberId) {
        this.remove(new LambdaQueryWrapper<UmsMemberHistory>()
                .eq(UmsMemberHistory::getMemberId, memberId));
    }

    @Override
    public void delete(List<Long> ids, Long memberId) {
        if (ids != null && !ids.isEmpty()) {
            this.remove(new LambdaQueryWrapper<UmsMemberHistory>()
                    .in(UmsMemberHistory::getId, ids)
                    .eq(UmsMemberHistory::getMemberId, memberId));
        }
    }
}
