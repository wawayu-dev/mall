package com.mimile.mall.common.util;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.hutool.jwt.JWTUtil;

import java.util.HashMap;
import java.util.Map;

public class JwtUtil {

    private static final String SECRET_KEY = "mimile_mall_secret_key";
    private static final int EXPIRATION_DAYS = 7;

    /**
     * 生成JWT token
     * @param memberId 会员ID
     * @param username 用户名
     * @return token字符串
     */
    public static String generateToken(Long memberId, String username) {
        DateTime now = DateTime.now();
        DateTime newTime = now.offsetNew(DateField.DAY_OF_YEAR, EXPIRATION_DAYS);

        Map<String, Object> payload = new HashMap<>();
        // 签发时间
        payload.put(JWTPayload.ISSUED_AT, now);
        // 过期时间
        payload.put(JWTPayload.EXPIRES_AT, newTime);
        // 生效时间
        payload.put(JWTPayload.NOT_BEFORE, now);
        // 载荷数据
        payload.put("memberId", memberId);
        payload.put("username", username);

        return JWTUtil.createToken(payload, SECRET_KEY.getBytes());
    }

    /**
     * 验证token是否有效
     * @param token token字符串
     * @return 是否有效
     */
    public static boolean verify(String token) {
        try {
            JWT jwt = JWTUtil.parseToken(token);
            boolean verifyKey = jwt.setKey(SECRET_KEY.getBytes()).verify();
            boolean verifyTime = jwt.validate(0);
            return verifyKey && verifyTime;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从token中获取会员ID
     * @param token token字符串
     * @return 会员ID
     */
    public static Long getMemberId(String token) {
        JWT jwt = JWTUtil.parseToken(token);
        Object memberId = jwt.getPayload("memberId");
        return memberId != null ? Long.valueOf(memberId.toString()) : null;
    }
    
    /**
     * 从token中获取用户名
     * @param token token字符串
     * @return 用户名
     */
    public static String getUsername(String token) {
        JWT jwt = JWTUtil.parseToken(token);
        return (String) jwt.getPayload("username");
    }
}