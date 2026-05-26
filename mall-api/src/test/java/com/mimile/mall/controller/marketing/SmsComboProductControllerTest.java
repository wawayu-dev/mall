package com.mimile.mall.controller.marketing;

import com.mimile.mall.entity.marketing.SmsComboProduct;
import com.mimile.mall.service.marketing.SmsComboProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SmsComboProductController.class)
class SmsComboProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsComboProductService comboProductService;

    @Test
    void testGetActiveCombos() throws Exception {
        SmsComboProduct combo = new SmsComboProduct();
        combo.setId(1L);
        when(comboProductService.getActiveCombos()).thenReturn(Collections.singletonList(combo));

        mockMvc.perform(get("/promotion/combo/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1L));
    }

    @Test
    void testCalculateComboPrice() throws Exception {
        when(comboProductService.calculateComboPrice(1L)).thenReturn(new BigDecimal("99.99"));

        mockMvc.perform(get("/promotion/combo/price/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(99.99));
    }
}
