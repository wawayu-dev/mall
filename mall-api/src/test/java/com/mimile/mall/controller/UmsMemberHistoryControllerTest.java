package com.mimile.mall.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.UmsMemberHistory;
import com.mimile.mall.service.UmsMemberHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMemberHistoryController.class)
class UmsMemberHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMemberHistoryService memberHistoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAddHistory() throws Exception {
        UmsMemberHistory history = new UmsMemberHistory();

        when(memberHistoryService.save(any(UmsMemberHistory.class))).thenReturn(true);

        mockMvc.perform(post("/member/history/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(history)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testListHistory() throws Exception {
        when(memberHistoryService.list()).thenReturn(Collections.singletonList(new UmsMemberHistory()));

        mockMvc.perform(get("/member/history/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
