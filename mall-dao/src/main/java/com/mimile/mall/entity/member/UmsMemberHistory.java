package com.mimile.mall.entity.member;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ums_member_history")
public class UmsMemberHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long memberId;
    
    private Long productId;
    
    private String memberNickname;
    
    private String memberIcon;
    
    private String productName;
    
    private String productPic;
    
    private String productSubTitle;
    
    private BigDecimal productPrice;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}