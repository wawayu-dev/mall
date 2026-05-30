package com.mimile.mall.controller.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminDashboardController.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JdbcTemplate jdbcTemplate;

    @Test
    void coreMetricsTest() throws Exception {
        when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM mall.ums_member"), eq(Long.class))).thenReturn(10L);
        when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM mall.pms_product"), eq(Long.class))).thenReturn(20L);
        when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM mall.oms_order"), eq(Long.class))).thenReturn(30L);
        when(jdbcTemplate.queryForObject(contains("SUM(pay_amount)"), eq(BigDecimal.class))).thenReturn(new BigDecimal("123.45"));

        mockMvc.perform(get("/admin/dashboard/coreMetrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalUsers").value(10))
                .andExpect(jsonPath("$.data.totalProducts").value(20))
                .andExpect(jsonPath("$.data.totalOrders").value(30));
    }

    @Test
    void newOldVisitorRatioTest() throws Exception {
        Map<String, Object> row = new HashMap<>();
        row.put("new_cnt", 5);
        row.put("old_cnt", 7);
        when(jdbcTemplate.queryForMap(contains("dwh_user_profile_daily"), any(LocalDate.class), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(row);

        mockMvc.perform(get("/admin/dashboard/newOldVisitorRatio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("新访客"))
                .andExpect(jsonPath("$.data[0].value").value(5))
                .andExpect(jsonPath("$.data[1].name").value("老访客"))
                .andExpect(jsonPath("$.data[1].value").value(7));
    }
}

