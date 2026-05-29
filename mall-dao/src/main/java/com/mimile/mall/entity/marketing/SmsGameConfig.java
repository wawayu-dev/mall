package com.mimile.mall.entity.marketing;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sms_game_config")
public class SmsGameConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 游戏类型：1-摇一摇，2-刮刮卡，3-砸金蛋
     */
    private Integer gameType;
    
    /**
     * 奖品类型：1-优惠券，2-积分，3-实物/包邮，4-折扣
     */
    private Integer prizeType;
    
    /**
     * 奖品名称
     */
    private String prizeName;
    
    /**
     * 奖品值（例如优惠券ID，积分数量等）
     */
    private String prizeValue;
    
    /**
     * 中奖概率 (0-100)
     */
    private Double probability;
    
    /**
     * 总库存
     */
    private Integer totalStock;
    
    /**
     * 剩余库存
     */
    private Integer remainStock;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
    private LocalDateTime createTime;
}
