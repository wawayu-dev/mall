package com.mimile.mall.controller.member;

import com.mimile.mall.controller.member.*;

import com.mimile.mall.entity.member.UmsIntegrationChangeHistory;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMemberBalanceLog;
import com.mimile.mall.service.member.UmsIntegrationChangeHistoryService;
import com.mimile.mall.service.member.UmsMemberBalanceLogService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UmsMemberFinanceController.class)
class UmsMemberFinanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMemberService memberService;

    @MockBean
    private UmsMemberBalanceLogService balanceLogService;

    @MockBean
    private UmsIntegrationChangeHistoryService integrationHistoryService;

    @Test
    void testGetFinanceSummary() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setBalance(new BigDecimal("100.50"));
        member.setIntegration(500);
        member.setHistoryIntegration(1000);

        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        mockMvc.perform(get("/member/finance/summary")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.balance").value(100.50))
                .andExpect(jsonPath("$.data.integration").value(500))
                .andExpect(jsonPath("$.data.historyIntegration").value(1000));
    }

    @Test
    void testGetBalanceHistory() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        UmsMemberBalanceLog log = new UmsMemberBalanceLog();
        log.setAmount(new BigDecimal("50.00"));
        when(balanceLogService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(Collections.singletonList(log));

        mockMvc.perform(get("/member/finance/balance/history")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].amount").value(50.00));
    }

    @Test
    void testGetIntegrationHistory() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        UmsIntegrationChangeHistory history = new UmsIntegrationChangeHistory();
        history.setChangeCount(100);
        when(integrationHistoryService.list(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(Collections.singletonList(history));

        mockMvc.perform(get("/member/finance/integration/history")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].changeCount").value(100));
    }
}