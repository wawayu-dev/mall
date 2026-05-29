package com.mimile.mall.controller.bigdata;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.common.api.UserBehaviorDTO;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.product.PmsProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@Tag(name = "BigDataController", description = "大数据接口支持")
@RequestMapping("/bigdata")
public class BigDataController {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private UmsMemberService memberService;

    @Autowired
    private PmsProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String TOPIC_USER_BEHAVIOR = "user_behavior_logs";
    private static final String REDIS_RECOMMEND_KEY_PREFIX = "recommend:user:";

    @Operation(summary = "接收前端用户行为埋点日志")
    @PostMapping("/behavior/upload")
    public CommonResult<Boolean> uploadBehavior(@RequestHeader(value = "Authorization", required = false) String token,
                                                @RequestBody UserBehaviorDTO behaviorDTO) {
        if (token != null && !token.isEmpty()) {
            try {
                UmsMember member = memberService.getCurrentMember(token);
                if (member != null) {
                    behaviorDTO.setMemberId(member.getId());
                }
            } catch (Exception e) {
                // 忽略解析token异常，视为未登录
            }
        }
        
        if (behaviorDTO.getTimestamp() == null) {
            behaviorDTO.setTimestamp(System.currentTimeMillis());
        }

        try {
            String jsonLog = objectMapper.writeValueAsString(behaviorDTO);
            kafkaTemplate.send(TOPIC_USER_BEHAVIOR, jsonLog);
            return CommonResult.success(true);
        } catch (JsonProcessingException e) {
            return CommonResult.failed("日志格式转换异常");
        }
    }

    @Operation(summary = "获取离线商品推荐结果")
    @GetMapping("/recommend")
    public CommonResult<List<PmsProduct>> getRecommendProducts(@RequestHeader(value = "Authorization", required = false) String token) {
        Long memberId = 0L; // 默认0表示未登录访客
        if (token != null && !token.isEmpty()) {
            try {
                UmsMember member = memberService.getCurrentMember(token);
                if (member != null) {
                    memberId = member.getId();
                }
            } catch (Exception e) {
                // 忽略异常
            }
        }

        String redisKey = REDIS_RECOMMEND_KEY_PREFIX + memberId;
        String recommendJson = stringRedisTemplate.opsForValue().get(redisKey);
        
        List<Long> productIds = new ArrayList<>();
        if (recommendJson != null && !recommendJson.isEmpty()) {
            try {
                productIds = objectMapper.readValue(recommendJson, new TypeReference<List<Long>>() {});
            } catch (JsonProcessingException e) {
                // 解析失败
            }
        }

        // 如果没有个性化推荐结果，可以给一个默认的推荐列表或者热卖商品列表
        if (productIds.isEmpty()) {
            // 这里可以回退到热卖商品，暂时固定返回空或默认配置
            return CommonResult.success(new ArrayList<>());
        }

        // 批量查询商品信息，并过滤出有库存的商品
        List<PmsProduct> recommendProducts = productService.listByIds(productIds);
        List<PmsProduct> result = recommendProducts.stream()
                .filter(p -> p.getStock() != null && p.getStock() > 0)
                .collect(Collectors.toList());

        return CommonResult.success(result);
    }
}
