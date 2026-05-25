package com.mimile.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mimile.mall.entity.PmsComment;
import com.mimile.mall.mapper.PmsCommentMapper;
import com.mimile.mall.service.PmsCommentService;
import org.springframework.stereotype.Service;

@Service
public class PmsCommentServiceImpl extends ServiceImpl<PmsCommentMapper, PmsComment> implements PmsCommentService {
}