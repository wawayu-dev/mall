package com.mimile.mall.controller.member;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMemberHistory;
import com.mimile.mall.service.member.UmsMemberHistoryService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMemberHistoryController.class)
class UmsMemberHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UmsMemberHistoryService historyService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testAddHistory() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setNickname("testuser");
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        UmsMemberHistory history = new UmsMemberHistory();
        history.setProductId(1001L);

        doNothing().when(historyService).add(any(UmsMemberHistory.class));

        mockMvc.perform(post("/member/history/add")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(history)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("添加成功"));
    }

    @Test
    void testListHistory() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        UmsMemberHistory history = new UmsMemberHistory();
        history.setProductId(1001L);
        when(historyService.list(1L, 1, 10)).thenReturn(Collections.singletonList(history));

        mockMvc.perform(get("/member/history/list")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].productId").value(1001L));
    }

    @Test
    void testDeleteHistory() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        doNothing().when(historyService).delete(any(List.class), any(Long.class));

        mockMvc.perform(delete("/member/history/delete")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("ids", "1,2,3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    void testClearHistory() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        doNothing().when(historyService).clear(1L);

        mockMvc.perform(delete("/member/history/clear")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("清空成功"));
    }
}
