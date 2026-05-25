package com.mimile.mall.entity.member;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
@Data
@TableName("ums_member_address")
public class UmsMemberAddress {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private String receiverName;
    private String phone;
    private String province;
    private String city;
    private String region;
    private String detailAddress;
    private Integer defaultStatus;
}