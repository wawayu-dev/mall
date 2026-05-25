package com.mimile.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("pms_comment")
public class PmsComment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long memberId;
    private String memberNickname;
    private String memberAvatar;
    private Long orderId;
    private Integer star;
    private String content;
    private String pics;
    private Integer showStatus;
    private LocalDateTime createTime;
}