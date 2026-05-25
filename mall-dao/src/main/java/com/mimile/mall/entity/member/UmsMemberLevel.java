package com.mimile.mall.entity.member;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("ums_member_level")
public class UmsMemberLevel {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 等级名称（如：银米、金米）
     */
    private String name;
    
    /**
     * 所需成长值
     */
    private Integer growthPoint;
    
    /**
     * 是否为默认等级：0->不是；1->是
     */
    private Integer defaultStatus;
    
    /**
     * 免运费标准
     */
    private BigDecimal freeFreightPoint;
    
    /**
     * 每次评价获取的成长值
     */
    private Integer commentGrowthPoint;
    
    /**
     * 折扣（如：0.9代表9折）
     */
    private BigDecimal discount;
    
    /**
     * 是否有免邮特权
     */
    private Integer priviledgeFreeFreight;
    
    /**
     * 是否有签到特权
     */
    private Integer priviledgeSignIn;
    
    /**
     * 是否有评论获奖励特权
     */
    private Integer priviledgeComment;
    
    /**
     * 是否有专享活动特权
     */
    private Integer priviledgePromotion;
    
    /**
     * 是否有会员价格特权
     */
    private Integer priviledgeMemberPrice;
    
    /**
     * 是否有生日特权
     */
    private Integer priviledgeBirthday;
    
    /**
     * 备注
     */
    private String note;
}