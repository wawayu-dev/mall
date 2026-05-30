package com.mimile.mall.controller.bigdata;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.product.PmsProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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

    private static final String TOPIC_BEHAVIOR_RAW = "mall_behavior_raw";
    private static final String REDIS_RECOMMEND_KEY_PREFIX = "recommend:user:";
    private static final String REDIS_EVENT_DEDUP_KEY_PREFIX = "bigdata:dedup:event:";
    private static final String FALLBACK_LOG_FILE = "logs/bigdata_kafka_fallback.log";

    @Operation(summary = "接收前端用户行为埋点日志")
    @PostMapping("/behavior/upload")
    public CommonResult<Boolean> uploadBehavior(@RequestHeader(value = "Authorization", required = false) String token,
                                                HttpServletRequest request,
                                                @RequestBody JsonNode payload) {
        if (payload == null || payload.isNull()) {
            return CommonResult.failed("请求体不能为空");
        }

        UmsMember member = null;
        if (token != null && !token.isEmpty()) {
            try {
                member = memberService.getCurrentMember(token);
            } catch (Exception ignored) {
            }
        }

        long now = System.currentTimeMillis();
        String ip = getClientIp(request);
        String ua = request != null ? request.getHeader("User-Agent") : null;
        if (isBot(ua)) {
            return CommonResult.success(true);
        }

        List<JsonNode> events = new ArrayList<>();
        if (payload.isArray()) {
            payload.forEach(events::add);
        } else if (payload.isObject()) {
            events.add(payload);
        } else {
            return CommonResult.failed("请求体格式错误");
        }

        for (JsonNode eventNode : events) {
            if (eventNode == null || !eventNode.isObject()) {
                continue;
            }
            ObjectNode event = ((ObjectNode) eventNode).deepCopy();

            String eventId = textOrEmpty(event.get("eventId"));
            if (eventId.isEmpty()) {
                eventId = UUID.randomUUID().toString();
                event.put("eventId", eventId);
            }

            if (isDuplicateEvent(eventId)) {
                continue;
            }

            if (!event.hasNonNull("timestamp") || event.path("timestamp").asLong(0) <= 0) {
                event.put("timestamp", now);
            }
            event.put("serverTime", now);

            if (!event.hasNonNull("ip") || textOrEmpty(event.get("ip")).isEmpty()) {
                event.put("ip", ip);
            }
            if (!event.hasNonNull("ua") || textOrEmpty(event.get("ua")).isEmpty()) {
                event.put("ua", ua == null ? "" : ua);
            }

            if (member != null && member.getId() != null) {
                event.put("memberId", member.getId());
                if (!event.has("userId") || event.get("userId").isNull() || textOrEmpty(event.get("userId")).isEmpty()) {
                    event.put("userId", String.valueOf(member.getId()));
                }
            }

            String deviceId = textOrEmpty(event.get("deviceId"));
            if (deviceId.isEmpty()) {
                deviceId = textOrEmpty(event.get("device_id"));
            }
            if (deviceId.isEmpty()) {
                deviceId = "unknown";
            }
            event.put("deviceId", deviceId);

            String eventType = textOrEmpty(event.get("eventType"));
            if (eventType.isEmpty()) {
                int behaviorType = event.path("behaviorType").asInt(0);
                if (behaviorType > 0) {
                    eventType = mapEventType(behaviorType);
                    event.put("eventType", eventType);
                }
            }
            if (eventType.isEmpty() && event.path("behaviorType").asInt(0) <= 0) {
                continue;
            }

            try {
                String jsonLog = objectMapper.writeValueAsString(event);
                String key = buildKafkaKey(event);
                var future = kafkaTemplate.send(TOPIC_BEHAVIOR_RAW, key, jsonLog);
                if (future != null) {
                    future.whenComplete((r, ex) -> {
                        if (ex != null) {
                            fallbackToLocal(jsonLog);
                        }
                    });
                } else {
                    fallbackToLocal(jsonLog);
                }
            } catch (JsonProcessingException ignored) {
            }
        }

        return CommonResult.success(true);
    }

    private String mapEventType(int behaviorType) {
        return switch (behaviorType) {
            case 1 -> "page_view";
            case 2 -> "product_click";
            case 3 -> "buy";
            case 5 -> "add_to_cart";
            default -> "unknown";
        };
    }

    private boolean isDuplicateEvent(String eventId) {
        try {
            Boolean ok = stringRedisTemplate.opsForValue()
                    .setIfAbsent(REDIS_EVENT_DEDUP_KEY_PREFIX + eventId, "1", Duration.ofDays(1));
            return ok == null || !ok;
        } catch (Exception e) {
            return false;
        }
    }

    private String buildKafkaKey(ObjectNode event) {
        String userId = textOrEmpty(event.get("userId"));
        if (!userId.isEmpty()) return userId;
        String deviceId = textOrEmpty(event.get("deviceId"));
        if (!deviceId.isEmpty()) return deviceId;
        String memberId = textOrEmpty(event.get("memberId"));
        if (!memberId.isEmpty()) return memberId;
        return "unknown";
    }

    private void fallbackToLocal(String jsonLog) {
        try {
            Path path = Path.of(FALLBACK_LOG_FILE);
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(
                    path,
                    jsonLog + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND
            );
        } catch (Exception ignored) {
        }
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return "";
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            String first = xff.split(",")[0].trim();
            if (!first.isEmpty()) return first;
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) return realIp.trim();
        String remote = request.getRemoteAddr();
        return remote == null ? "" : remote;
    }

    private boolean isBot(String ua) {
        if (ua == null) return false;
        String s = ua.toLowerCase();
        return s.contains("bot") || s.contains("spider") || s.contains("crawler");
    }

    private String textOrEmpty(JsonNode node) {
        if (node == null || node.isNull()) return "";
        String text = node.asText("");
        return text == null ? "" : text;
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
