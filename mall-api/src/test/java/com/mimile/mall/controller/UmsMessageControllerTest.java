package com.mimile.mall.controller;

import com.mimile.mall.entity.UmsMessage;
import com.mimile.mall.service.UmsMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMessageController.class)
class UmsMessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMessageService messageService;

    @Test
    void testListMessages() throws Exception {
        when(messageService.list()).thenReturn(Collections.singletonList(new UmsMessage()));

        mockMvc.perform(get("/member/message/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testMarkAsRead() throws Exception {
        when(messageService.updateById(any(UmsMessage.class))).thenReturn(true);

        mockMvc.perform(put("/member/message/read/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
}