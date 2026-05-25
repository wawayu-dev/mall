package com.mimile.mall.entity.member;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data
@TableName("ums_third_party_shop")
public class UmsThirdPartyShop {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private String name;
    private String description;
    private Integer status;
    private Integer type; // 0->个人版, 1->商家版
    private LocalDateTime createTime;
}