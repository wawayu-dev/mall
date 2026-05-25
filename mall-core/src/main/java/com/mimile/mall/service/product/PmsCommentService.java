package com.mimile.mall.service.product;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mimile.mall.entity.product.PmsComment;

import java.util.List;

public interface PmsCommentService extends IService<PmsComment> {
    
    /**
     * 添加评论，并赠送积分
     */
    void addComment(PmsComment comment, Long memberId);

    /**
     * 分页获取商品的评论列表
     */
    List<PmsComment> listByProduct(Long productId, Integer pageNum, Integer pageSize);
}