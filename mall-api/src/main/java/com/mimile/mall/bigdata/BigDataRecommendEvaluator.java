package com.mimile.mall.bigdata;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMemberHistory;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.member.UmsMemberHistoryService;
import com.mimile.mall.service.product.PmsProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class BigDataRecommendEvaluator {

    @Autowired
    private UmsMemberHistoryService historyService;

    @Autowired
    private PmsProductService productService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String REDIS_EVAL_LAST_KEY = "bigdata:eval:rec:last";

    public EvalResult evalAndPersist(int k) {
        int topK = Math.max(1, Math.min(k, 50));

        List<UmsMemberHistory> histories = historyService.list(new LambdaQueryWrapper<UmsMemberHistory>()
                .select(UmsMemberHistory::getMemberId, UmsMemberHistory::getProductId, UmsMemberHistory::getCreateTime)
                .isNotNull(UmsMemberHistory::getMemberId)
                .isNotNull(UmsMemberHistory::getProductId)
                .isNotNull(UmsMemberHistory::getCreateTime));

        Map<Long, List<UmsMemberHistory>> byUser = histories.stream()
                .filter(h -> h.getMemberId() != null && h.getMemberId() > 0)
                .filter(h -> h.getProductId() != null && h.getProductId() > 0)
                .collect(Collectors.groupingBy(UmsMemberHistory::getMemberId));

        Map<Long, Map<Long, Double>> userTrain = new HashMap<>();
        Map<Long, Set<Long>> userTest = new HashMap<>();

        Set<Long> trainItemsUniverse = new HashSet<>();

        for (Map.Entry<Long, List<UmsMemberHistory>> entry : byUser.entrySet()) {
            List<UmsMemberHistory> list = new ArrayList<>(entry.getValue());
            list.sort(Comparator.comparing(UmsMemberHistory::getCreateTime));

            if (list.size() < 5) continue;

            int splitIdx = (int) Math.floor(list.size() * 0.8);
            splitIdx = Math.max(1, Math.min(splitIdx, list.size() - 1));

            Map<Long, Double> train = new HashMap<>();
            Set<Long> seen = new HashSet<>();
            for (int i = 0; i < splitIdx; i++) {
                Long pid = list.get(i).getProductId();
                if (pid == null || pid <= 0) continue;
                train.merge(pid, 1.0, Double::sum);
                seen.add(pid);
                trainItemsUniverse.add(pid);
            }
            if (train.size() < 2) continue;

            Set<Long> test = new HashSet<>();
            for (int i = splitIdx; i < list.size(); i++) {
                Long pid = list.get(i).getProductId();
                if (pid == null || pid <= 0) continue;
                if (!seen.contains(pid)) {
                    test.add(pid);
                }
            }
            if (test.isEmpty()) continue;

            userTrain.put(entry.getKey(), train);
            userTest.put(entry.getKey(), test);
        }

        Map<Long, Double> itemSum = new HashMap<>();
        Map<Long, Map<Long, Double>> co = new HashMap<>();
        for (Map<Long, Double> train : userTrain.values()) {
            List<Map.Entry<Long, Double>> items = new ArrayList<>(train.entrySet());
            for (Map.Entry<Long, Double> e : items) {
                itemSum.merge(e.getKey(), e.getValue(), Double::sum);
            }
            for (int i = 0; i < items.size(); i++) {
                long a = items.get(i).getKey();
                double wa = items.get(i).getValue();
                for (int j = i + 1; j < items.size(); j++) {
                    long b = items.get(j).getKey();
                    double wb = items.get(j).getValue();
                    double inc = wa * wb;
                    co.computeIfAbsent(a, kk -> new HashMap<>()).merge(b, inc, Double::sum);
                    co.computeIfAbsent(b, kk -> new HashMap<>()).merge(a, inc, Double::sum);
                }
            }
        }

        Map<Long, List<Long>> itemTop = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Double>> entry : co.entrySet()) {
            long itemId = entry.getKey();
            Double denomLeft = itemSum.get(itemId);
            if (denomLeft == null || denomLeft <= 0) continue;

            List<Map.Entry<Long, Double>> sims = new ArrayList<>();
            for (Map.Entry<Long, Double> e : entry.getValue().entrySet()) {
                Double denomRight = itemSum.get(e.getKey());
                if (denomRight == null || denomRight <= 0) continue;
                double sim = e.getValue() / Math.sqrt(denomLeft * denomRight);
                if (Double.isFinite(sim) && sim > 0) {
                    sims.add(Map.entry(e.getKey(), sim));
                }
            }
            sims.sort(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()));
            itemTop.put(itemId, sims.stream().limit(100).map(Map.Entry::getKey).toList());
        }

        List<Long> hot = hotProductIds(200);

        double cfPrecisionSum = 0;
        double cfRecallSum = 0;
        double hotPrecisionSum = 0;
        double hotRecallSum = 0;
        int userCount = 0;

        Set<Long> cfRecUnique = new HashSet<>();
        Set<Long> hotRecUnique = new HashSet<>();

        for (Map.Entry<Long, Map<Long, Double>> entry : userTrain.entrySet()) {
            Long userId = entry.getKey();
            Map<Long, Double> train = entry.getValue();
            Set<Long> test = userTest.get(userId);
            if (test == null || test.isEmpty()) continue;

            Set<Long> seen = train.keySet();

            List<Long> cfRec = recommendFromItemCf(train, itemTop, topK, seen);
            List<Long> hotRec = recommendFromHot(hot, topK, seen);

            int cfHits = hits(cfRec, test);
            int hotHits = hits(hotRec, test);

            cfPrecisionSum += (double) cfHits / topK;
            cfRecallSum += (double) cfHits / test.size();
            hotPrecisionSum += (double) hotHits / topK;
            hotRecallSum += (double) hotHits / test.size();

            cfRecUnique.addAll(cfRec);
            hotRecUnique.addAll(hotRec);
            userCount++;
        }

        double cfPrecision = userCount == 0 ? 0 : cfPrecisionSum / userCount;
        double cfRecall = userCount == 0 ? 0 : cfRecallSum / userCount;
        double hotPrecision = userCount == 0 ? 0 : hotPrecisionSum / userCount;
        double hotRecall = userCount == 0 ? 0 : hotRecallSum / userCount;

        double cfCoverage = trainItemsUniverse.isEmpty() ? 0 : (double) cfRecUnique.size() / trainItemsUniverse.size();
        double hotCoverage = trainItemsUniverse.isEmpty() ? 0 : (double) hotRecUnique.size() / trainItemsUniverse.size();

        String conclusion = conclusion(cfPrecision, cfRecall, hotPrecision, hotRecall);

        EvalResult result = new EvalResult(System.currentTimeMillis(), topK, userCount,
                cfPrecision, cfRecall, cfCoverage,
                hotPrecision, hotRecall, hotCoverage,
                conclusion);

        try {
            String json = objectMapper.writeValueAsString(result);
            stringRedisTemplate.opsForValue().set(REDIS_EVAL_LAST_KEY, json, Duration.ofDays(7));
        } catch (Exception ignored) {
        }

        return result;
    }

    public EvalResult loadLast() {
        try {
            String json = stringRedisTemplate.opsForValue().get(REDIS_EVAL_LAST_KEY);
            if (json == null || json.isBlank()) return null;
            return objectMapper.readValue(json, new TypeReference<EvalResult>() {});
        } catch (Exception ignored) {
            return null;
        }
    }

    private List<Long> recommendFromItemCf(Map<Long, Double> train, Map<Long, List<Long>> itemTop, int k, Set<Long> seen) {
        Map<Long, Double> scores = new HashMap<>();
        for (Map.Entry<Long, Double> e : train.entrySet()) {
            long seed = e.getKey();
            double seedW = e.getValue();
            List<Long> sim = itemTop.getOrDefault(seed, List.of());
            for (int i = 0; i < sim.size() && i < 100; i++) {
                long cand = sim.get(i);
                if (seen.contains(cand)) continue;
                double w = seedW * (1.0 / (i + 1));
                scores.merge(cand, w, Double::sum);
            }
        }
        return scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(k)
                .map(Map.Entry::getKey)
                .toList();
    }

    private List<Long> recommendFromHot(List<Long> hot, int k, Set<Long> seen) {
        List<Long> res = new ArrayList<>();
        for (Long id : hot) {
            if (id == null) continue;
            if (seen.contains(id)) continue;
            res.add(id);
            if (res.size() >= k) break;
        }
        return res;
    }

    private int hits(List<Long> rec, Set<Long> gt) {
        int hit = 0;
        for (Long id : rec) {
            if (id != null && gt.contains(id)) hit++;
        }
        return hit;
    }

    private List<Long> hotProductIds(int count) {
        try {
            int size = Math.max(1, Math.min(count, 200));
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

    private String conclusion(double cfPrecision, double cfRecall, double hotPrecision, double hotRecall) {
        boolean pBetter = cfPrecision >= hotPrecision;
        boolean rBetter = cfRecall >= hotRecall;
        if (pBetter && rBetter) return "ItemCF 优于热门推荐（Precision/Recall 均更高）";
        if (pBetter) return "ItemCF Precision 更高，但 Recall 不占优";
        if (rBetter) return "ItemCF Recall 更高，但 Precision 不占优";
        return "热门推荐整体更稳（ItemCF 暂未超过 baseline）";
    }

    public record EvalResult(
            long timestampMs,
            int k,
            int userCount,
            double itemCfPrecisionAtK,
            double itemCfRecallAtK,
            double itemCfCoverage,
            double hotPrecisionAtK,
            double hotRecallAtK,
            double hotCoverage,
            String conclusion
    ) {
    }
}

