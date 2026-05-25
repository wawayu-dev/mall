package com.mimile.mall.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.product.PmsComment;
import com.mimile.mall.entity.member.UmsIntegrationChangeHistory;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.mapper.product.PmsCommentMapper;
import com.mimile.mall.service.product.PmsCommentService;
import com.mimile.mall.service.member.UmsIntegrationChangeHistoryService;
import com.mimile.mall.service.member.UmsMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PmsCommentServiceImpl extends ServiceImpl<PmsCommentMapper, PmsComment> implements PmsCommentService {

    @Autowired
    private UmsMemberService memberService;
    
    @Autowired
    private UmsIntegrationChangeHistoryService integrationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(PmsComment comment, Long memberId) {
        UmsMember member = memberService.getById(memberId);
        if (member == null) {
            throw new RuntimeException("用户不存在");
        }

        comment.setMemberId(memberId);
        comment.setMemberNickname(member.getNickname());
        comment.setMemberAvatar(member.getAvatar());
        comment.setCreateTime(LocalDateTime.now());
        comment.setShowStatus(1); // 默认显示
        this.save(comment);

        // 赠送积分 (例如评价一次赠送 50 积分)
        int rewardIntegration = 50;
        
        UmsMember updateMember = new UmsMember();
        updateMember.setId(memberId);
        updateMember.setIntegration((member.getIntegration() == null ? 0 : member.getIntegration()) + rewardIntegration);
        updateMember.setHistoryIntegration((member.getHistoryIntegration() == null ? 0 : member.getHistoryIntegration()) + rewardIntegration);
        memberService.updateById(updateMember);

        // 记录积分获取历史
        UmsIntegrationChangeHistory history = new UmsIntegrationChangeHistory();
        history.setMemberId(memberId);
        history.setCreateTime(LocalDateTime.now());
        history.setChangeType(0); // 增加
        history.setChangeCount(rewardIntegration);
        history.setOperateMan("system");
        history.setOperateNote("发表评价，赠送积分");
        history.setSourceType(2); // 系统赠送
        integrationService.save(history);
    }

    @Override
    public List<PmsComment> listByProduct(Long productId, Integer pageNum, Integer pageSize) {
        Page<PmsComment> page = new Page<>(pageNum, pageSize);
        Page<PmsComment> result = this.page(page, new LambdaQueryWrapper<PmsComment>()
                .eq(PmsComment::getProductId, productId)
                .eq(PmsComment::getShowStatus, 1)
                .orderByDesc(PmsComment::getCreateTime));
        return result.getRecords();
    }
}