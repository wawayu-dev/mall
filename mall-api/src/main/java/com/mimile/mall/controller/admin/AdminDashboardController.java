package com.mimile.mall.controller.admin;

import com.mimile.mall.common.api.CommonResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "AdminDashboardController", description = "后台仪表盘（ECharts）数据接口")
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public record CoreMetrics(Long totalUsers, Long totalProducts, Long totalOrders, BigDecimal sevenDaysSales) {}

    public record TrendData(List<String> dates, List<Long> pv, List<Long> uv, List<Long> ip) {}

    public record PieItem(Long value, String name) {}

    public record SessionSummaryItem(String dt,
                                     String userKey,
                                     String sessionId2,
                                     LocalDateTime sessionStart,
                                     LocalDateTime sessionEnd,
                                     Long durationSeconds,
                                     Long pv,
                                     Long eventCount,
                                     Long ipCount,
                                     String entryUrl,
                                     String exitUrl) {}

    public record SessionPage(List<SessionSummaryItem> list, Long total, Integer pageNum, Integer pageSize) {}

    public record SessionEventItem(LocalDateTime eventTime,
                                   String eventType,
                                   String url,
                                   String referrer,
                                   String targetId) {}

    @Operation(summary = "核心指标（会员数、商品数、订单数、近七日销售额）")
    @GetMapping("/coreMetrics")
    public CommonResult<CoreMetrics> coreMetrics() {
        Long totalUsers = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM mall.ums_member", Long.class);
        Long totalProducts = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM mall.pms_product", Long.class);
        Long totalOrders = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM mall.oms_order", Long.class);

        BigDecimal sevenDaysSales = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(pay_amount), 0) " +
                        "FROM mall.oms_order " +
                        "WHERE status IN (1,2,3) AND create_time >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)",
                BigDecimal.class
        );

        return CommonResult.success(new CoreMetrics(
                totalUsers == null ? 0L : totalUsers,
                totalProducts == null ? 0L : totalProducts,
                totalOrders == null ? 0L : totalOrders,
                sevenDaysSales == null ? BigDecimal.ZERO : sevenDaysSales
        ));
    }

    @Operation(summary = "PV/UV/IP 趋势（默认近 7 天，按天）")
    @GetMapping("/trafficAnalysis")
    public CommonResult<TrendData> trafficAnalysis(
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end,
            @RequestParam(value = "granularity", required = false, defaultValue = "day") String granularity
    ) {
        LocalDate endDate = (end == null || end.isBlank()) ? LocalDate.now() : LocalDate.parse(end, DATE_FMT);
        LocalDate startDate = (start == null || start.isBlank()) ? endDate.minusDays(6) : LocalDate.parse(start, DATE_FMT);

        List<String> dates = new ArrayList<>();
        List<Long> pvList = new ArrayList<>();
        List<Long> uvList = new ArrayList<>();
        List<Long> ipList = new ArrayList<>();

        if ("hour".equalsIgnoreCase(granularity)) {
            String sql = "SELECT dt, hour, SUM(pv) pv, SUM(uv) uv, SUM(ip) ip " +
                    "FROM mall_dwh.dwh_page_agg_hourly " +
                    "WHERE dt BETWEEN ? AND ? " +
                    "GROUP BY dt, hour " +
                    "ORDER BY dt, hour";
            jdbcTemplate.query(sql, rs -> {
                String dt = rs.getDate("dt").toLocalDate().format(DATE_FMT);
                int hour = rs.getInt("hour");
                dates.add(dt + " " + String.format("%02d", hour) + ":00");
                pvList.add(rs.getLong("pv"));
                uvList.add(rs.getLong("uv"));
                ipList.add(rs.getLong("ip"));
            }, startDate, endDate);
        } else {
            String sql = "SELECT dt, SUM(pv) pv, SUM(uv) uv, SUM(ip) ip " +
                    "FROM mall_dwh.dwh_page_agg_hourly " +
                    "WHERE dt BETWEEN ? AND ? " +
                    "GROUP BY dt " +
                    "ORDER BY dt";
            jdbcTemplate.query(sql, rs -> {
                String dt = rs.getDate("dt").toLocalDate().format(DATE_FMT);
                dates.add(dt);
                pvList.add(rs.getLong("pv"));
                uvList.add(rs.getLong("uv"));
                ipList.add(rs.getLong("ip"));
            }, startDate, endDate);
        }

        return CommonResult.success(new TrendData(dates, pvList, uvList, ipList));
    }

    @Operation(summary = "页面访问比例（TopN，默认近 7 天 Top5）")
    @GetMapping("/pageAccessRatio")
    public CommonResult<List<PieItem>> pageAccessRatio(
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end,
            @RequestParam(value = "topN", required = false, defaultValue = "5") Integer topN
    ) {
        LocalDate endDate = (end == null || end.isBlank()) ? LocalDate.now() : LocalDate.parse(end, DATE_FMT);
        LocalDate startDate = (start == null || start.isBlank()) ? endDate.minusDays(6) : LocalDate.parse(start, DATE_FMT);

        String sql = "SELECT page, SUM(pv) pv " +
                "FROM mall_dwh.dwh_page_agg_hourly " +
                "WHERE dt BETWEEN ? AND ? " +
                "GROUP BY page " +
                "ORDER BY pv DESC " +
                "LIMIT ?";

        List<PieItem> items = jdbcTemplate.query(sql, (rs, rowNum) -> new PieItem(
                rs.getLong("pv"),
                normalizePageName(rs.getString("page"))
        ), startDate, endDate, topN == null ? 5 : topN);

        return CommonResult.success(items);
    }

    @Operation(summary = "商品访问比例（TopN，默认近 7 天 Top5）")
    @GetMapping("/productAccessRatio")
    public CommonResult<List<PieItem>> productAccessRatio(
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end,
            @RequestParam(value = "topN", required = false, defaultValue = "5") Integer topN
    ) {
        LocalDate endDate = (end == null || end.isBlank()) ? LocalDate.now() : LocalDate.parse(end, DATE_FMT);
        LocalDate startDate = (start == null || start.isBlank()) ? endDate.minusDays(6) : LocalDate.parse(start, DATE_FMT);

        String sql = "SELECT t.product_id, COALESCE(p.name, CONCAT('商品#', t.product_id)) name, SUM(t.pv) pv " +
                "FROM mall_dwh.dwh_product_agg_hourly t " +
                "LEFT JOIN mall.pms_product p ON p.id = t.product_id " +
                "WHERE t.dt BETWEEN ? AND ? " +
                "GROUP BY t.product_id, p.name " +
                "ORDER BY pv DESC " +
                "LIMIT ?";

        List<PieItem> items = jdbcTemplate.query(sql, (rs, rowNum) -> new PieItem(
                rs.getLong("pv"),
                rs.getString("name")
        ), startDate, endDate, topN == null ? 5 : topN);

        return CommonResult.success(items);
    }

    @Operation(summary = "访客区域分布（简化版：按 IP 段映射到大区，默认近 7 天）")
    @GetMapping("/visitorRegion")
    public CommonResult<List<PieItem>> visitorRegion(
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end,
            @RequestParam(value = "topN", required = false, defaultValue = "4") Integer topN
    ) {
        LocalDate endDate = (end == null || end.isBlank()) ? LocalDate.now() : LocalDate.parse(end, DATE_FMT);
        LocalDate startDate = (start == null || start.isBlank()) ? endDate.minusDays(6) : LocalDate.parse(start, DATE_FMT);

        String sql = "SELECT ip, COUNT(*) cnt " +
                "FROM mall_dwh.dwh_visit_detail " +
                "WHERE dt BETWEEN ? AND ? AND ip IS NOT NULL AND ip <> '' AND event_type = 'page_view' " +
                "GROUP BY ip";

        Map<String, Long> regionCount = new LinkedHashMap<>();
        jdbcTemplate.query(sql, rs -> {
            String ip = rs.getString("ip");
            long cnt = rs.getLong("cnt");
            String region = mapIpToRegion(ip);
            regionCount.put(region, regionCount.getOrDefault(region, 0L) + cnt);
        }, startDate, endDate);

        List<Map.Entry<String, Long>> sorted = new ArrayList<>(regionCount.entrySet());
        sorted.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));

        int limit = topN == null ? 4 : topN;
        List<PieItem> result = new ArrayList<>();
        long others = 0L;
        for (int i = 0; i < sorted.size(); i++) {
            if (i < limit - 1) {
                result.add(new PieItem(sorted.get(i).getValue(), sorted.get(i).getKey()));
            } else {
                others += sorted.get(i).getValue();
            }
        }
        if (others > 0) {
            result.add(new PieItem(others, "其他"));
        }
        if (result.isEmpty()) {
            result.add(new PieItem(0L, "其他"));
        }

        return CommonResult.success(result);
    }

    @Operation(summary = "新老访客比例（基于数仓 user_profile 的 first_seen_dt，默认近 7 天）")
    @GetMapping("/newOldVisitorRatio")
    public CommonResult<List<PieItem>> newOldVisitorRatio(
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end
    ) {
        LocalDate endDate = (end == null || end.isBlank()) ? LocalDate.now() : LocalDate.parse(end, DATE_FMT);
        LocalDate startDate = (start == null || start.isBlank()) ? endDate.minusDays(6) : LocalDate.parse(start, DATE_FMT);

        String sql = "SELECT " +
                "SUM(CASE WHEN first_seen_dt >= ? THEN 1 ELSE 0 END) AS new_cnt, " +
                "SUM(CASE WHEN first_seen_dt < ? THEN 1 ELSE 0 END) AS old_cnt " +
                "FROM mall_dwh.dwh_user_profile_daily " +
                "WHERE dt = ?";

        Map<String, Object> row = jdbcTemplate.queryForMap(sql, startDate, startDate, endDate);
        long newCnt = ((Number) row.getOrDefault("new_cnt", 0)).longValue();
        long oldCnt = ((Number) row.getOrDefault("old_cnt", 0)).longValue();

        List<PieItem> res = new ArrayList<>();
        res.add(new PieItem(newCnt, "新访客"));
        res.add(new PieItem(oldCnt, "老访客"));
        return CommonResult.success(res);
    }

    @Operation(summary = "转化漏斗（默认近 7 天，访问→注册→加购→订单→支付）")
    @GetMapping("/conversionFunnel")
    public CommonResult<List<PieItem>> conversionFunnel(
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end
    ) {
        LocalDate endDate = (end == null || end.isBlank()) ? LocalDate.now() : LocalDate.parse(end, DATE_FMT);
        LocalDate startDate = (start == null || start.isBlank()) ? endDate.minusDays(6) : LocalDate.parse(start, DATE_FMT);

        long visit = countEvents(startDate, endDate, "page_view", false);
        long registerUsers = countEvents(startDate, endDate, "register", true);
        long cartUsers = countEvents(startDate, endDate, "add_to_cart", true);
        long orderUsers = countEvents(startDate, endDate, "order_create", true);
        long payUsers = countEvents(startDate, endDate, "buy", true);

        List<PieItem> funnel = new ArrayList<>();
        funnel.add(new PieItem(visit, "访问"));
        funnel.add(new PieItem(registerUsers, "注册/登录"));
        funnel.add(new PieItem(cartUsers, "加入购物车"));
        funnel.add(new PieItem(orderUsers, "生成订单"));
        funnel.add(new PieItem(payUsers, "支付成功"));
        return CommonResult.success(funnel);
    }

    @Operation(summary = "会话列表（按 session 汇总，默认近 7 天）")
    @GetMapping("/sessions")
    public CommonResult<SessionPage> sessions(@RequestParam(value = "start", required = false) String start,
                                             @RequestParam(value = "end", required = false) String end,
                                             @RequestParam(value = "pageNum", required = false, defaultValue = "1") Integer pageNum,
                                             @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        LocalDate endDate = (end == null || end.isBlank()) ? LocalDate.now() : LocalDate.parse(end, DATE_FMT);
        LocalDate startDate = (start == null || start.isBlank()) ? endDate.minusDays(6) : LocalDate.parse(start, DATE_FMT);

        int pn = pageNum == null || pageNum <= 0 ? 1 : pageNum;
        int ps = pageSize == null || pageSize <= 0 ? 10 : Math.min(pageSize, 50);
        int offset = (pn - 1) * ps;

        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mall_dwh.dwh_session_summary WHERE dt BETWEEN ? AND ?",
                Long.class,
                startDate, endDate
        );
        if (total == null) total = 0L;

        String sql = "SELECT dt, user_key, session_id2, session_start, session_end, duration_seconds, event_count, pv, ip_count, entry_url, exit_url " +
                "FROM mall_dwh.dwh_session_summary " +
                "WHERE dt BETWEEN ? AND ? " +
                "ORDER BY dt DESC, session_start DESC " +
                "LIMIT ? OFFSET ?";

        List<SessionSummaryItem> list = jdbcTemplate.query(sql, (rs, rowNum) -> new SessionSummaryItem(
                rs.getDate("dt").toLocalDate().format(DATE_FMT),
                rs.getString("user_key"),
                rs.getString("session_id2"),
                toLocalDateTime(rs.getTimestamp("session_start")),
                toLocalDateTime(rs.getTimestamp("session_end")),
                rs.getLong("duration_seconds"),
                rs.getLong("pv"),
                rs.getLong("event_count"),
                rs.getLong("ip_count"),
                rs.getString("entry_url"),
                rs.getString("exit_url")
        ), startDate, endDate, ps, offset);

        return CommonResult.success(new SessionPage(list, total, pn, ps));
    }

    @Operation(summary = "会话访问序列（按 event_time 排序）")
    @GetMapping("/sessionEvents")
    public CommonResult<List<SessionEventItem>> sessionEvents(@RequestParam("dt") String dt,
                                                             @RequestParam("sessionId2") String sessionId2,
                                                             @RequestParam(value = "limit", required = false, defaultValue = "200") Integer limit) {
        if (dt == null || dt.isBlank() || sessionId2 == null || sessionId2.isBlank()) {
            return CommonResult.success(List.of());
        }
        LocalDate date = LocalDate.parse(dt, DATE_FMT);
        int l = limit == null || limit <= 0 ? 200 : Math.min(limit, 500);

        String sql = "SELECT event_time, event_type, url, referrer, target_id " +
                "FROM mall_dwh.dwh_visit_detail " +
                "WHERE dt = ? AND session_id2 = ? " +
                "ORDER BY event_time ASC " +
                "LIMIT ?";

        List<SessionEventItem> list = jdbcTemplate.query(sql, (rs, rowNum) -> new SessionEventItem(
                toLocalDateTime(rs.getTimestamp("event_time")),
                rs.getString("event_type"),
                rs.getString("url"),
                rs.getString("referrer"),
                rs.getString("target_id")
        ), date, sessionId2, l);

        return CommonResult.success(list);
    }

    private long countEvents(LocalDate start, LocalDate end, String eventType, boolean distinctUser) {
        if (distinctUser) {
            Long v = jdbcTemplate.queryForObject(
                    "SELECT COUNT(DISTINCT user_key) FROM mall_dwh.dwh_visit_detail WHERE dt BETWEEN ? AND ? AND event_type = ?",
                    Long.class,
                    start, end, eventType
            );
            return v == null ? 0L : v;
        }
        Long v = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM mall_dwh.dwh_visit_detail WHERE dt BETWEEN ? AND ? AND event_type = ?",
                Long.class,
                start, end, eventType
        );
        return v == null ? 0L : v;
    }

    private LocalDateTime toLocalDateTime(Timestamp ts) {
        if (ts == null) return null;
        return ts.toLocalDateTime();
    }

    private String normalizePageName(String raw) {
        if (raw == null) return "未知页面";
        if (raw.contains("/mall/home")) return "首页";
        if (raw.contains("/mall/product/list")) return "商品列表";
        if (raw.contains("/mall/product/detail")) return "商品详情";
        if (raw.contains("/mall/cart")) return "购物车";
        if (raw.contains("/mall/member")) return "个人中心";
        return raw.length() > 32 ? raw.substring(0, 32) : raw;
    }

    private String mapIpToRegion(String ip) {
        if (ip == null || ip.isBlank()) return "其他";
        if (ip.startsWith("10.") || ip.startsWith("192.168.") || ip.startsWith("172.16.")) return "内网";
        String[] parts = ip.split("\\.");
        if (parts.length < 1) return "其他";
        try {
            int first = Integer.parseInt(parts[0]);
            if (first <= 49) return "华东";
            if (first <= 99) return "华南";
            if (first <= 149) return "华北";
            if (first <= 199) return "西南";
            return "其他";
        } catch (NumberFormatException e) {
            return "其他";
        }
    }
}
