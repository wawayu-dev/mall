package com.mimile.mall.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@TableName("ums_member")
public class UmsMember {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long levelId;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private BigDecimal balance;
    private Integer integration;
    private Integer historyIntegration;
    private Integer status;
    private LocalDateTime createTime;
}