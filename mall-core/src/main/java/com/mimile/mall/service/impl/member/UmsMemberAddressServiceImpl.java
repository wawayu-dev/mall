package com.mimile.mall.service.impl.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.member.UmsMemberAddress;
import com.mimile.mall.mapper.member.UmsMemberAddressMapper;
import com.mimile.mall.service.member.UmsMemberAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UmsMemberAddressServiceImpl extends ServiceImpl<UmsMemberAddressMapper, UmsMemberAddress> implements UmsMemberAddressService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int add(UmsMemberAddress address) {
        if (address.getDefaultStatus() == null) {
            address.setDefaultStatus(0);
        }
        if (address.getDefaultStatus() == 1) {
            // 如果新增的地址是默认地址，需要把该用户的其他地址改为非默认
            this.update(new LambdaUpdateWrapper<UmsMemberAddress>()
                    .eq(UmsMemberAddress::getMemberId, address.getMemberId())
                    .set(UmsMemberAddress::getDefaultStatus, 0));
        }
        return this.baseMapper.insert(address);
    }

    @Override
    public int delete(Long id, Long memberId) {
        return this.baseMapper.delete(new LambdaQueryWrapper<UmsMemberAddress>()
                .eq(UmsMemberAddress::getId, id)
                .eq(UmsMemberAddress::getMemberId, memberId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(Long id, UmsMemberAddress address) {
        address.setId(id);
        if (address.getDefaultStatus() != null && address.getDefaultStatus() == 1) {
            // 如果修改的地址是默认地址，需要把该用户的其他地址改为非默认
            this.update(new LambdaUpdateWrapper<UmsMemberAddress>()
                    .eq(UmsMemberAddress::getMemberId, address.getMemberId())
                    .ne(UmsMemberAddress::getId, id)
                    .set(UmsMemberAddress::getDefaultStatus, 0));
        }
        return this.baseMapper.updateById(address);
    }

    @Override
    public List<UmsMemberAddress> list(Long memberId) {
        return this.baseMapper.selectList(new LambdaQueryWrapper<UmsMemberAddress>()
                .eq(UmsMemberAddress::getMemberId, memberId)
                .orderByDesc(UmsMemberAddress::getDefaultStatus));
    }

    @Override
    public UmsMemberAddress getItem(Long id, Long memberId) {
        return this.baseMapper.selectOne(new LambdaQueryWrapper<UmsMemberAddress>()
                .eq(UmsMemberAddress::getId, id)
                .eq(UmsMemberAddress::getMemberId, memberId));
    }
}
