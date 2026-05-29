package com.mimile.mall.common.api;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserBehaviorDTO {
    /**
     * 用户ID (未登录可为空)
     */
    private Long memberId;
    
    /**
     * 行为类型: 1-浏览, 2-点击, 3-购买, 4-收藏, 5-加购
     */
    private Integer behaviorType;
    
    /**
     * 目标ID (例如商品ID, 分类ID等)
     */
    private Long targetId;
    
    /**
     * 行为发生的时间戳
     */
    private Long timestamp;
    
    /**
     * 客户端IP
     */
    private String ip;
    
    /**
     * 设备类型/指纹
     */
    private String deviceId;
}
