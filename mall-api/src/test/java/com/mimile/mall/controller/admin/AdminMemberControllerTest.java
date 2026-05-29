package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.member.UmsIntegrationChangeHistoryService;
import com.mimile.mall.service.member.UmsMemberBalanceLogService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminMemberController.class)
class AdminMemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMemberService memberService;

    @MockBean
    private UmsMemberBalanceLogService balanceLogService;

    @MockBean
    private UmsIntegrationChangeHistoryService integrationLogService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testList() throws Exception {
        Page<UmsMember> page = new Page<>();
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setUsername("testadmin");
        page.setRecords(Collections.singletonList(member));

        when(memberService.page(any(), any())).thenReturn(page);

        mockMvc.perform(get("/admin/member/list")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].username").value("testadmin"));
    }

    @Test
    void testUpdateBalance() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setBalance(new BigDecimal("100"));

        when(memberService.getById(1L)).thenReturn(member);
        when(memberService.updateById(any())).thenReturn(true);
        when(balanceLogService.save(any())).thenReturn(true);

        mockMvc.perform(post("/admin/member/updateBalance/1")
                .param("amount", "50")
                .param("note", "recharge"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
