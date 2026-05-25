package com.mimile.mall.entity.member;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ums_integration_change_history")
public class UmsIntegrationChangeHistory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    
    /**
     * 改变类型：0->增加；1->减少
     */
    private Integer changeType;
    
    /**
     * 积分改变数量
     */
    private Integer changeCount;
    
    /**
     * 操作人员
     */
    private String operateMan;
    
    /**
     * 操作备注
     */
    private String operateNote;
    
    /**
     * 积分来源：0->购物；1->管理员修改；2->系统赠送
     */
    private Integer sourceType;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}