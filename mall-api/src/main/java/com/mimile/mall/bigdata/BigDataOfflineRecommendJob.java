package com.mimile.mall.bigdata;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMemberHistory;
import com.mimile.mall.entity.order.OmsCartItem;
import com.mimile.mall.entity.order.OmsOrder;
import com.mimile.mall.entity.order.OmsOrderItem;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.member.UmsMemberHistoryService;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.order.OmsCartItemService;
import com.mimile.mall.service.order.OmsOrderItemService;
import com.mimile.mall.service.order.OmsOrderService;
import com.mimile.mall.service.product.PmsProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class BigDataOfflineRecommendJob {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UmsMemberService memberService;

    @Autowired
    private UmsMemberHistoryService historyService;

    @Autowired
    private OmsCartItemService cartItemService;

    @Autowired
    private OmsOrderService orderService;

    @Autowired
    private OmsOrderItemService orderItemService;

    @Autowired
    private PmsProductService productService;

    private static final String REDIS_RECOMMEND_KEY_PREFIX = "recommend:user:";
    private static final String REDIS_ITEM_SIM_KEY_PREFIX = "recommend:item:";
    private static final String REDIS_ALSO_VIEWED_KEY_PREFIX = "recommend:also_viewed:";

    @EventListener(ApplicationReadyEvent.class)
    public void runOnStartup() {
        try {
            runOnce();
        } catch (Exception ignored) {
        }
    }

    @Scheduled(cron = "0 0 * * * ?")
    public void runHourly() {
        try {
            runOnce();
        } catch (Exception ignored) {
        }
    }

    private void runOnce() {
        Map<Long, Map<Long, Double>> userItemWeights = new HashMap<>();

        List<UmsMemberHistory> histories = historyService.list(new LambdaQueryWrapper<UmsMemberHistory>()
                .select(UmsMemberHistory::getMemberId, UmsMemberHistory::getProductId)
                .isNotNull(UmsMemberHistory::getMemberId)
                .isNotNull(UmsMemberHistory::getProductId));
        for (UmsMemberHistory h : histories) {
            if (h.getMemberId() == null || h.getMemberId() <= 0) continue;
            if (h.getProductId() == null || h.getProductId() <= 0) continue;
            userItemWeights
                    .computeIfAbsent(h.getMemberId(), k -> new HashMap<>())
                    .merge(h.getProductId(), 1.0, Double::sum);
        }

        List<OmsCartItem> cartItems = cartItemService.list(new LambdaQueryWrapper<OmsCartItem>()
                .select(OmsCartItem::getMemberId, OmsCartItem::getProductId, OmsCartItem::getQuantity, OmsCartItem::getDeleteStatus)
                .eq(OmsCartItem::getDeleteStatus, 0)
                .isNotNull(OmsCartItem::getMemberId)
                .isNotNull(OmsCartItem::getProductId));
        for (OmsCartItem c : cartItems) {
            if (c.getMemberId() == null || c.getMemberId() <= 0) continue;
            if (c.getProductId() == null || c.getProductId() <= 0) continue;
            int qty = c.getQuantity() == null || c.getQuantity() <= 0 ? 1 : c.getQuantity();
            double w = 3.0 * Math.min(5, qty);
            userItemWeights
                    .computeIfAbsent(c.getMemberId(), k -> new HashMap<>())
                    .merge(c.getProductId(), w, Double::sum);
        }

        List<OmsOrder> orders = orderService.list(new LambdaQueryWrapper<OmsOrder>()
                .select(OmsOrder::getId, OmsOrder::getMemberId, OmsOrder::getStatus)
                .isNotNull(OmsOrder::getId)
                .isNotNull(OmsOrder::getMemberId)
                .ge(OmsOrder::getStatus, 1));
        Map<Long, Long> orderIdToMemberId = new HashMap<>();
        List<Long> orderIds = new ArrayList<>();
        for (OmsOrder o : orders) {
            if (o.getId() == null || o.getId() <= 0) continue;
            if (o.getMemberId() == null || o.getMemberId() <= 0) continue;
            orderIdToMemberId.put(o.getId(), o.getMemberId());
            orderIds.add(o.getId());
        }

        for (int start = 0; start < orderIds.size(); start += 500) {
            int end = Math.min(orderIds.size(), start + 500);
            List<Long> batch = orderIds.subList(start, end);
            List<OmsOrderItem> items = orderItemService.list(new LambdaQueryWrapper<OmsOrderItem>()
                    .select(OmsOrderItem::getOrderId, OmsOrderItem::getProductId, OmsOrderItem::getProductQuantity)
                    .in(OmsOrderItem::getOrderId, batch)
                    .isNotNull(OmsOrderItem::getProductId));
            for (OmsOrderItem it : items) {
                if (it.getOrderId() == null) continue;
                Long memberId = orderIdToMemberId.get(it.getOrderId());
                if (memberId == null || memberId <= 0) continue;
                if (it.getProductId() == null || it.getProductId() <= 0) continue;
                int qty = it.getProductQuantity() == null || it.getProductQuantity() <= 0 ? 1 : it.getProductQuantity();
                double w = 5.0 * Math.min(5, qty);
                userItemWeights
                        .computeIfAbsent(memberId, k -> new HashMap<>())
                        .merge(it.getProductId(), w, Double::sum);
            }
        }

        Map<Long, Double> itemSum = new HashMap<>();
        Map<Long, Map<Long, Double>> co = new HashMap<>();

        for (Map<Long, Double> items : userItemWeights.values()) {
            if (items.size() < 2) {
                for (Map.Entry<Long, Double> e : items.entrySet()) {
                    itemSum.merge(e.getKey(), e.getValue(), Double::sum);
                }
                continue;
            }

            List<Map.Entry<Long, Double>> list = new ArrayList<>(items.entrySet());
            for (Map.Entry<Long, Double> e : list) {
                itemSum.merge(e.getKey(), e.getValue(), Double::sum);
            }
            for (int i = 0; i < list.size(); i++) {
                long a = list.get(i).getKey();
                double wa = list.get(i).getValue();
                for (int j = i + 1; j < list.size(); j++) {
                    long b = list.get(j).getKey();
                    double wb = list.get(j).getValue();
                    double inc = wa * wb;
                    co.computeIfAbsent(a, k -> new HashMap<>()).merge(b, inc, Double::sum);
                    co.computeIfAbsent(b, k -> new HashMap<>()).merge(a, inc, Double::sum);
                }
            }
        }

        Map<Long, List<Long>> topSim = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Double>> entry : co.entrySet()) {
            long itemId = entry.getKey();
            Double denomLeft = itemSum.get(itemId);
            if (denomLeft == null || denomLeft <= 0) continue;

            List<Map.Entry<Long, Double>> sims = new ArrayList<>();
            for (Map.Entry<Long, Double> e : entry.getValue().entrySet()) {
                long other = e.getKey();
                Double denomRight = itemSum.get(other);
                if (denomRight == null || denomRight <= 0) continue;
                double sim = e.getValue() / Math.sqrt(denomLeft * denomRight);
                if (Double.isFinite(sim) && sim > 0) {
                    sims.add(Map.entry(other, sim));
                }
            }

            sims.sort(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()));
            List<Long> ids = sims.stream().limit(50).map(Map.Entry::getKey).toList();
            topSim.put(itemId, ids);
        }

        writeItemSimilarities(topSim);
        writeUserRecommendations(userItemWeights, topSim);
        writeGuestRecommendations();
    }

    private void writeItemSimilarities(Map<Long, List<Long>> topSim) {
        for (Map.Entry<Long, List<Long>> e : topSim.entrySet()) {
            long itemId = e.getKey();
            List<Long> ids = e.getValue();
            try {
                String json = objectMapper.writeValueAsString(ids);
                stringRedisTemplate.opsForValue().set(REDIS_ITEM_SIM_KEY_PREFIX + itemId, json, Duration.ofHours(2));
                stringRedisTemplate.opsForValue().set(REDIS_ALSO_VIEWED_KEY_PREFIX + itemId, json, Duration.ofHours(2));
            } catch (Exception ignored) {
            }
        }
    }

    private void writeUserRecommendations(Map<Long, Map<Long, Double>> userItemWeights, Map<Long, List<Long>> topSim) {
        Set<Long> allCandidateIds = new HashSet<>();
        Map<Long, List<Long>> userTop = new HashMap<>();

        List<UmsMember> members = memberService.list(new LambdaQueryWrapper<UmsMember>().select(UmsMember::getId));
        for (UmsMember m : members) {
            if (m.getId() == null || m.getId() <= 0) continue;
            Map<Long, Double> interacted = userItemWeights.getOrDefault(m.getId(), Map.of());
            if (interacted.isEmpty()) continue;

            Set<Long> seen = interacted.keySet();
            Map<Long, Double> scores = new HashMap<>();

            for (Map.Entry<Long, Double> it : interacted.entrySet()) {
                long seed = it.getKey();
                double seedW = it.getValue();
                List<Long> sim = topSim.getOrDefault(seed, List.of());
                for (int i = 0; i < sim.size() && i < 50; i++) {
                    long cand = sim.get(i);
                    if (seen.contains(cand)) continue;
                    double w = seedW * (1.0 / (i + 1));
                    scores.merge(cand, w, Double::sum);
                }
            }

            List<Long> ranked = scores.entrySet().stream()
                    .sorted(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()))
                    .limit(200)
                    .map(Map.Entry::getKey)
                    .toList();

            if (ranked.isEmpty()) continue;
            userTop.put(m.getId(), ranked);
            allCandidateIds.addAll(ranked);
        }

        if (userTop.isEmpty()) return;

        Map<Long, PmsProduct> productMap = new HashMap<>();
        if (!allCandidateIds.isEmpty()) {
            List<PmsProduct> products = productService.listByIds(new ArrayList<>(allCandidateIds));
            for (PmsProduct p : products) {
                if (p != null && p.getId() != null) {
                    productMap.put(p.getId(), p);
                }
            }
        }

        for (Map.Entry<Long, List<Long>> e : userTop.entrySet()) {
            Long memberId = e.getKey();
            List<Long> ranked = e.getValue();

            List<Long> filtered = new ArrayList<>();
            for (Long pid : ranked) {
                PmsProduct p = productMap.get(pid);
                if (p == null) continue;
                if (p.getPublishStatus() == null || p.getPublishStatus() != 1) continue;
                if (p.getStock() == null || p.getStock() <= 0) continue;
                filtered.add(pid);
                if (filtered.size() >= 50) break;
            }

            if (filtered.isEmpty()) continue;

            try {
                String json = objectMapper.writeValueAsString(filtered);
                stringRedisTemplate.opsForValue().set(REDIS_RECOMMEND_KEY_PREFIX + memberId, json, Duration.ofHours(2));
            } catch (Exception ignored) {
            }
        }
    }

    private void writeGuestRecommendations() {
        try {
            List<Long> hot = productService.listHot(1, 50).getList().stream()
                    .filter(p -> p.getId() != null)
                    .filter(p -> p.getPublishStatus() != null && p.getPublishStatus() == 1)
                    .filter(p -> p.getStock() != null && p.getStock() > 0)
                    .map(PmsProduct::getId)
                    .toList();
            String json = objectMapper.writeValueAsString(hot);
            stringRedisTemplate.opsForValue().set(REDIS_RECOMMEND_KEY_PREFIX + 0L, json, Duration.ofHours(2));
        } catch (Exception ignored) {
        }
    }
}
