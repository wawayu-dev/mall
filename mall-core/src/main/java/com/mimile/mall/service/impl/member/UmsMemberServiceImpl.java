package com.mimile.mall.service.impl.member;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.common.exception.Asserts;
import com.mimile.mall.common.util.JwtUtil;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.mapper.member.UmsMemberMapper;
import com.mimile.mall.service.member.UmsMemberService;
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

    @Override
    public UmsMember registerAnonymous(String phone) {
        if (phone == null || phone.isEmpty()) {
            Asserts.fail("手机号不能为空");
        }
        long count = this.count(new LambdaQueryWrapper<UmsMember>().eq(UmsMember::getPhone, phone));
        if (count > 0) {
            Asserts.fail("该手机号已注册，请直接登录");
        }
        
        // 自动生成8位随机密码
        String rawPassword = RandomUtil.randomNumbers(8);
        UmsMember member = new UmsMember();
        member.setPhone(phone);
        member.setUsername(phone); // 默认手机号作为用户名
        member.setPassword(rawPassword);
        // 生成默认昵称
        if (phone.length() >= 4) {
            member.setNickname("用户_" + phone.substring(phone.length() - 4));
        } else {
            member.setNickname("匿名用户");
        }
        
        // 复用之前的注册逻辑(会自动加密密码并初始化默认值)
        this.register(member);
        
        // 将明文密码临时放回返回对象中，以便前端展示给用户保存
        member.setPassword(rawPassword);
        return member;
    }

    @Override
    public UmsMember getCurrentMember(String token) {
        if (token == null || token.isEmpty()) {
            Asserts.fail("未登录或token已过期");
        }
        
        // 去除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!JwtUtil.verify(token)) {
            Asserts.fail("未登录或token已过期");
        }

        Long memberId = JwtUtil.getMemberId(token);
        if (memberId == null) {
            Asserts.fail("token解析失败");
        }

        UmsMember member = this.getById(memberId);
        if (member != null) {
            member.setPassword(null); // 擦除密码
        }
        return member;
    }

    @Override
    public boolean updateMemberInfo(UmsMember member) {
        if (member.getId() == null) {
            Asserts.fail("会员ID不能为空");
        }
        
        // 如果传入了密码，则需要加密后更新
        if (member.getPassword() != null && !member.getPassword().isEmpty()) {
            String hashPassword = BCrypt.hashpw(member.getPassword(), BCrypt.gensalt());
            member.setPassword(hashPassword);
        } else {
            // 如果密码为空，则不更新密码字段
            member.setPassword(null);
        }

        return this.updateById(member);
    }
}
