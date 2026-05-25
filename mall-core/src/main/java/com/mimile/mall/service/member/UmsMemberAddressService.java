package com.mimile.mall.service.member;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.member.UmsMemberAddress;

import java.util.List;

public interface UmsMemberAddressService extends IService<UmsMemberAddress> {
    /**
     * 添加收货地址
     */
    int add(UmsMemberAddress address);

    /**
     * 删除收货地址
     */
    int delete(Long id, Long memberId);

    /**
     * 修改收货地址
     */
    int update(Long id, UmsMemberAddress address);

    /**
     * 返回当前用户的收货地址
     */
    List<UmsMemberAddress> list(Long memberId);

    /**
     * 获取地址详情
     */
    UmsMemberAddress getItem(Long id, Long memberId);
}
