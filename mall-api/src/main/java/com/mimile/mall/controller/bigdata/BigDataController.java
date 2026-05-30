package com.mimile.mall.controller.bigdata;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mimile.mall.bigdata.BigDataRecommendEvaluator;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.order.OmsCartItem;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.order.OmsCartItemService;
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
import java.util.Comparator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private OmsCartItemService cartItemService;

    @Autowired
    private BigDataRecommendEvaluator recommendEvaluator;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String TOPIC_BEHAVIOR_RAW = "mall_behavior_raw";
    private static final String REDIS_RECOMMEND_KEY_PREFIX = "recommend:user:";
    private static final String REDIS_EVENT_DEDUP_KEY_PREFIX = "bigdata:dedup:event:";
    private static final String FALLBACK_LOG_FILE = "logs/bigdata_kafka_fallback.log";
    private static final String REDIS_USER_RECENT_KEY_PREFIX = "bigdata:user:recent:";
    private static final String REDIS_DEVICE_RECENT_KEY_PREFIX = "bigdata:device:recent:";
    private static final String REDIS_ITEM_SIM_KEY_PREFIX = "recommend:item:";
    private static final String REDIS_ALSO_VIEWED_KEY_PREFIX = "recommend:also_viewed:";
    private static final String REDIS_RECOMMEND_MODE_KEY = "bigdata:rec:mode";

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

            long targetId = safeLong(event.get("targetId"));
            int behaviorType = event.path("behaviorType").asInt(0);
            if (targetId > 0 && (behaviorType == 1 || behaviorType == 2 || behaviorType == 3 || behaviorType == 5)) {
                appendRecentProduct(REDIS_DEVICE_RECENT_KEY_PREFIX + deviceId, targetId);
                long memberId = event.path("memberId").asLong(0);
                if (memberId > 0) {
                    appendRecentProduct(REDIS_USER_RECENT_KEY_PREFIX + memberId, targetId);
                }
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
    public CommonResult<List<PmsProduct>> getRecommendProducts(@RequestHeader(value = "Authorization", required = false) String token,
                                                              @RequestHeader(value = "X-Device-Id", required = false) String deviceId,
                                                              @RequestParam(value = "count", required = false, defaultValue = "8") Integer count) {
        int limit = count == null || count <= 0 ? 8 : Math.min(count, 50);

        String mode = "";
        try {
            mode = stringRedisTemplate.opsForValue().get(REDIS_RECOMMEND_MODE_KEY);
        } catch (Exception ignored) {
        }
        if ("hot".equalsIgnoreCase(mode)) {
            return CommonResult.success(loadProductsOrdered(hotProductIds(limit * 2), limit));
        }

        Long memberId = resolveMemberId(token);

        List<Long> productIds = new ArrayList<>();
        if (memberId != null && memberId > 0) {
            productIds = readIdListFromRedis(REDIS_RECOMMEND_KEY_PREFIX + memberId);
        }

        if (productIds.isEmpty() && deviceId != null && !deviceId.isBlank()) {
            productIds = recommendFromRecent(REDIS_DEVICE_RECENT_KEY_PREFIX + deviceId, limit);
        }

        if (productIds.isEmpty()) {
            productIds = readIdListFromRedis(REDIS_RECOMMEND_KEY_PREFIX + 0L);
        }

        if (productIds.isEmpty()) {
            productIds = hotProductIds(limit * 2);
        }

        return CommonResult.success(loadProductsOrdered(productIds, limit));
    }

    @Operation(summary = "获取当前推荐模式（cf/hot）")
    @GetMapping("/recommend/mode")
    public CommonResult<String> getRecommendMode() {
        try {
            String mode = stringRedisTemplate.opsForValue().get(REDIS_RECOMMEND_MODE_KEY);
            if (mode == null || mode.isBlank()) mode = "cf";
            return CommonResult.success(mode);
        } catch (Exception ignored) {
            return CommonResult.success("cf");
        }
    }

    @Operation(summary = "设置推荐模式（用于回滚）")
    @PostMapping("/recommend/mode")
    public CommonResult<Boolean> setRecommendMode(@RequestParam("mode") String mode) {
        String v = mode == null ? "" : mode.trim().toLowerCase();
        if (!v.equals("cf") && !v.equals("hot")) {
            return CommonResult.failed("mode 只支持 cf/hot");
        }
        try {
            if (v.equals("cf")) {
                stringRedisTemplate.delete(REDIS_RECOMMEND_MODE_KEY);
            } else {
                stringRedisTemplate.opsForValue().set(REDIS_RECOMMEND_MODE_KEY, v);
            }
        } catch (Exception ignored) {
        }
        return CommonResult.success(true);
    }

    @Operation(summary = "获取最近一次推荐评估结果")
    @GetMapping("/recommend/eval")
    public CommonResult<BigDataRecommendEvaluator.EvalResult> getRecommendEval(@RequestParam(value = "k", required = false, defaultValue = "10") Integer k) {
        BigDataRecommendEvaluator.EvalResult last = recommendEvaluator.loadLast();
        if (last == null || (k != null && k > 0 && last.k() != Math.min(k, 50))) {
            last = recommendEvaluator.evalAndPersist(k == null ? 10 : k);
        }
        return CommonResult.success(last);
    }

    @Operation(summary = "手动触发一次推荐评估")
    @PostMapping("/recommend/eval/run")
    public CommonResult<BigDataRecommendEvaluator.EvalResult> runRecommendEval(@RequestParam(value = "k", required = false, defaultValue = "10") Integer k) {
        return CommonResult.success(recommendEvaluator.evalAndPersist(k == null ? 10 : k));
    }

    @Operation(summary = "浏览该商品的用户同时浏览了（also-viewed）")
    @GetMapping("/recommend/also-viewed")
    public CommonResult<List<PmsProduct>> alsoViewed(@RequestParam("productId") Long productId,
                                                    @RequestParam(value = "count", required = false, defaultValue = "8") Integer count) {
        int limit = count == null || count <= 0 ? 8 : Math.min(count, 50);
        if (productId == null || productId <= 0) {
            return CommonResult.success(new ArrayList<>());
        }

        List<Long> ids = readIdListFromRedis(REDIS_ALSO_VIEWED_KEY_PREFIX + productId);
        if (ids.isEmpty()) {
            ids = readIdListFromRedis(REDIS_ITEM_SIM_KEY_PREFIX + productId);
        }
        if (ids.isEmpty()) {
            ids = hotProductIds(limit * 2);
        }

        return CommonResult.success(loadProductsOrdered(ids, limit));
    }

    @Operation(summary = "根据购物车中的商品推荐商品")
    @GetMapping("/recommend/by-cart")
    public CommonResult<List<PmsProduct>> recommendByCart(@RequestHeader(value = "Authorization", required = false) String token,
                                                         @RequestParam(value = "count", required = false, defaultValue = "8") Integer count) {
        int limit = count == null || count <= 0 ? 8 : Math.min(count, 50);
        Long memberId = resolveMemberId(token);
        if (memberId == null || memberId <= 0) {
            return CommonResult.success(loadProductsOrdered(hotProductIds(limit * 2), limit));
        }

        List<OmsCartItem> cartItems = cartItemService.list(memberId);
        if (cartItems == null || cartItems.isEmpty()) {
            return CommonResult.success(loadProductsOrdered(hotProductIds(limit * 2), limit));
        }

        Set<Long> seed = cartItems.stream()
                .map(OmsCartItem::getProductId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());
        if (seed.isEmpty()) {
            return CommonResult.success(loadProductsOrdered(hotProductIds(limit * 2), limit));
        }

        Map<Long, Double> scores = new HashMap<>();
        for (OmsCartItem item : cartItems) {
            Long pid = item.getProductId();
            if (pid == null || pid <= 0) continue;
            int qty = item.getQuantity() == null || item.getQuantity() <= 0 ? 1 : item.getQuantity();

            List<Long> sim = readIdListFromRedis(REDIS_ITEM_SIM_KEY_PREFIX + pid);
            for (int i = 0; i < sim.size() && i < 50; i++) {
                long cand = sim.get(i);
                if (seed.contains(cand)) continue;
                double w = (1.0 / (i + 1)) * Math.min(5, qty);
                scores.merge(cand, w, Double::sum);
            }
        }

        List<Long> ids = scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()))
                .map(Map.Entry::getKey)
                .toList();

        if (ids.isEmpty()) {
            ids = hotProductIds(limit * 2);
        }

        return CommonResult.success(loadProductsOrdered(ids, limit));
    }

    private Long resolveMemberId(String token) {
        if (token == null || token.isEmpty()) return 0L;
        try {
            UmsMember member = memberService.getCurrentMember(token);
            if (member != null && member.getId() != null) {
                return member.getId();
            }
        } catch (Exception ignored) {
        }
        return 0L;
    }

    private void appendRecentProduct(String key, long productId) {
        try {
            String value = String.valueOf(productId);
            stringRedisTemplate.opsForList().leftPush(key, value);
            stringRedisTemplate.opsForList().trim(key, 0, 49);
            stringRedisTemplate.expire(key, Duration.ofDays(7));
        } catch (Exception ignored) {
        }
    }

    private long safeLong(JsonNode node) {
        if (node == null || node.isNull()) return 0L;
        if (node.isNumber()) return node.asLong(0);
        String s = node.asText("");
        if (s == null || s.isBlank()) return 0L;
        try {
            return Long.parseLong(s.trim());
        } catch (Exception ignored) {
            return 0L;
        }
    }

    private List<Long> readIdListFromRedis(String key) {
        try {
            String json = stringRedisTemplate.opsForValue().get(key);
            if (json == null || json.isEmpty()) return new ArrayList<>();
            return objectMapper.readValue(json, new TypeReference<List<Long>>() {});
        } catch (Exception ignored) {
            return new ArrayList<>();
        }
    }

    private List<Long> recommendFromRecent(String recentKey, int limit) {
        List<String> recent = new ArrayList<>();
        try {
            List<String> raw = stringRedisTemplate.opsForList().range(recentKey, 0, 49);
            if (raw != null) {
                recent.addAll(raw);
            }
        } catch (Exception ignored) {
        }

        if (recent.isEmpty()) return new ArrayList<>();

        List<Long> seeds = new ArrayList<>();
        Set<Long> seedSet = new HashSet<>();
        for (String s : recent) {
            if (s == null || s.isBlank()) continue;
            try {
                long pid = Long.parseLong(s.trim());
                if (pid > 0 && seedSet.add(pid)) {
                    seeds.add(pid);
                }
            } catch (Exception ignored) {
            }
        }
        if (seeds.isEmpty()) return new ArrayList<>();

        Map<Long, Double> scores = new HashMap<>();
        for (int seedIdx = 0; seedIdx < seeds.size() && seedIdx < 20; seedIdx++) {
            long seed = seeds.get(seedIdx);
            double recencyW = 1.0 / (seedIdx + 1);

            List<Long> sim = readIdListFromRedis(REDIS_ITEM_SIM_KEY_PREFIX + seed);
            for (int i = 0; i < sim.size() && i < 50; i++) {
                long cand = sim.get(i);
                if (seedSet.contains(cand)) continue;
                double w = (1.0 / (i + 1)) * recencyW;
                scores.merge(cand, w, Double::sum);
            }
        }

        return scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(limit * 5L)
                .map(Map.Entry::getKey)
                .toList();
    }

    private List<Long> hotProductIds(int count) {
        try {
            int size = Math.max(1, Math.min(count, 100));
            return productService.listHot(1, size).getList().stream()
                    .filter(p -> p.getId() != null)
                    .filter(p -> p.getPublishStatus() != null && p.getPublishStatus() == 1)
                    .filter(p -> p.getStock() != null && p.getStock() > 0)
                    .map(PmsProduct::getId)
                    .toList();
        } catch (Exception ignored) {
            return new ArrayList<>();
        }
    }

    private List<PmsProduct> loadProductsOrdered(List<Long> ids, int limit) {
        if (ids == null || ids.isEmpty()) return new ArrayList<>();

        List<Long> unique = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (Long id : ids) {
            if (id == null || id <= 0) continue;
            if (seen.add(id)) unique.add(id);
            if (unique.size() >= limit * 3) break;
        }
        if (unique.isEmpty()) return new ArrayList<>();

        List<PmsProduct> products = productService.listByIds(unique);
        Map<Long, PmsProduct> map = new HashMap<>();
        for (PmsProduct p : products) {
            if (p != null && p.getId() != null) {
                map.put(p.getId(), p);
            }
        }

        List<PmsProduct> result = new ArrayList<>();
        for (Long id : unique) {
            PmsProduct p = map.get(id);
            if (p == null) continue;
            if (p.getPublishStatus() == null || p.getPublishStatus() != 1) continue;
            if (p.getStock() == null || p.getStock() <= 0) continue;
            result.add(p);
            if (result.size() >= limit) break;
        }
        return result;
    }
}
