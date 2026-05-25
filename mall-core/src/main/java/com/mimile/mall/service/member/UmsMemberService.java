package com.mimile.mall.service.member;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.member.UmsMember;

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

    /**
     * 匿名购买时自动注册(手机号快捷注册)
     * @param phone 手机号
     * @return 注册后的会员信息（包含自动生成的初始密码）
     */
    UmsMember registerAnonymous(String phone);

    /**
     * 根据Token获取当前登录的会员信息
     * @param token JWT token
     * @return 当前会员信息
     */
    UmsMember getCurrentMember(String token);

    /**
     * 修改会员信息
     * @param member 会员信息
     * @return 是否修改成功
     */
    boolean updateMemberInfo(UmsMember member);
}
