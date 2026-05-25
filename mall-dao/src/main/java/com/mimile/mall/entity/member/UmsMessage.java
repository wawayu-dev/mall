package com.mimile.mall.entity.member;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ums_message")
public class UmsMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private String title;
    private String content;
    private Integer type; // 0:系统通知 1:降价通知 2:订单状态
    private Integer readStatus; // 0:未读 1:已读
    private LocalDateTime createTime;
}