package com.mimile.mall.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.UmsGiftCard;
import com.mimile.mall.service.UmsGiftCardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsGiftCardController.class)
class UmsGiftCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsGiftCardService giftCardService;

    @Test
    void testBindGiftCard() throws Exception {
        mockMvc.perform(post("/member/giftCard/bind")
                .param("cardNumber", "123456789")
                .param("password", "abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("绑定成功"));
    }

    @Test
    void testListGiftCards() throws Exception {
        when(giftCardService.list()).thenReturn(Collections.singletonList(new UmsGiftCard()));

        mockMvc.perform(get("/member/giftCard/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
