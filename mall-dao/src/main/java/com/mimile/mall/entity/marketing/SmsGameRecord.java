package com.mimile.mall.entity.marketing;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data
@TableName("sms_game_record")
public class SmsGameRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private Integer gameType;
    private Integer prizeType;
    private String prizeName;
    private LocalDateTime createTime;
}