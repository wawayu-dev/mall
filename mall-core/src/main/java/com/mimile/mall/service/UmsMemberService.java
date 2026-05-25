package com.mimile.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.UmsMember;

public interface UmsMemberService extends IService<UmsMember> {

    /**
     * 会员注册
     * @param member 会员信息
     * @return 注册后的会员信息
     */
    UmsMember register(UmsMember member);

    /**
     * 会员登录
     * @param username 用户名/手机号/邮箱
     * @param password 密码
     * @return JWT token
     */
    String login(String username, String password);
}
