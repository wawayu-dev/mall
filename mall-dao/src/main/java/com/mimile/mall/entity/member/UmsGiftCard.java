package com.mimile.mall.entity.member;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@TableName("ums_gift_card")
public class UmsGiftCard {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String cardNo;
    private String password;
    private BigDecimal balance;
    private Long memberId;
    private LocalDateTime bindTime;
    private Integer status;
    private LocalDateTime createTime;
}