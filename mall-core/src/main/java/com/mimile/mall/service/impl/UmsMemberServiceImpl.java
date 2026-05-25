package com.mimile.mall.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.common.exception.Asserts;
import com.mimile.mall.common.util.JwtUtil;
import com.mimile.mall.entity.UmsMember;
import com.mimile.mall.mapper.UmsMemberMapper;
import com.mimile.mall.service.UmsMemberService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class UmsMemberServiceImpl extends ServiceImpl<UmsMemberMapper, UmsMember> implements UmsMemberService {

    @Override
    public UmsMember register(UmsMember member) {
        // 1. 检查用户名、手机号是否已存在
        if (member.getUsername() != null) {
            long count = this.count(new LambdaQueryWrapper<UmsMember>().eq(UmsMember::getUsername, member.getUsername()));
            if (count > 0) {
                Asserts.fail("该用户名已存在");
            }
        }
        if (member.getPhone() != null) {
            long count = this.count(new LambdaQueryWrapper<UmsMember>().eq(UmsMember::getPhone, member.getPhone()));
            if (count > 0) {
                Asserts.fail("该手机号已注册");
            }
        }

        // 2. 密码加密
        if (member.getPassword() != null) {
            String hashPassword = BCrypt.hashpw(member.getPassword(), BCrypt.gensalt());
            member.setPassword(hashPassword);
        }

        // 3. 设置默认值
        member.setStatus(1); // 默认启用
        member.setCreateTime(LocalDateTime.now());
        member.setBalance(BigDecimal.ZERO);
        member.setIntegration(0);
        member.setHistoryIntegration(0);
        
        // 4. 保存到数据库
        this.save(member);
        
        // 擦除返回的密码
        member.setPassword(null);
        return member;
    }

    @Override
    public String login(String username, String password) {
        // 1. 根据用户名或手机号查询用户
        UmsMember member = this.getOne(new LambdaQueryWrapper<UmsMember>()
                .eq(UmsMember::getUsername, username)
                .or()
                .eq(UmsMember::getPhone, username)
                .or()
                .eq(UmsMember::getEmail, username)
                .last("LIMIT 1"));

        if (member == null) {
            Asserts.fail("用户名或密码错误");
        }
        if (member.getStatus() == 0) {
            Asserts.fail("该账号已被禁用");
        }

        // 2. 校验密码
        if (!BCrypt.checkpw(password, member.getPassword())) {
            Asserts.fail("用户名或密码错误");
        }

        // 3. 生成JWT token
        return JwtUtil.generateToken(member.getId(), member.getUsername());
    }
}
