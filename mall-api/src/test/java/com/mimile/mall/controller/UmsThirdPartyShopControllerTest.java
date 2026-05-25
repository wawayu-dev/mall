package com.mimile.mall.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.UmsThirdPartyShop;
import com.mimile.mall.service.UmsThirdPartyShopService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsThirdPartyShopController.class)
class UmsThirdPartyShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsThirdPartyShopService thirdPartyShopService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testOpenShop() throws Exception {
        UmsThirdPartyShop shop = new UmsThirdPartyShop();

        when(thirdPartyShopService.save(any(UmsThirdPartyShop.class))).thenReturn(true);

        mockMvc.perform(post("/member/shop/open")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(shop)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testGetShopInfo() throws Exception {
        mockMvc.perform(get("/member/shop/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
