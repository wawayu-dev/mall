package com.mimile.mall.controller.marketing;

import com.mimile.mall.entity.marketing.SmsFullReductionGift;
import com.mimile.mall.service.marketing.SmsFullReductionGiftService;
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

@WebMvcTest(SmsFullReductionGiftController.class)
class SmsFullReductionGiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsFullReductionGiftService fullReductionGiftService;

    @Test
    void testGetActiveGifts() throws Exception {
        SmsFullReductionGift gift = new SmsFullReductionGift();
        gift.setId(1L);
        when(fullReductionGiftService.getActiveGifts()).thenReturn(Collections.singletonList(gift));

        mockMvc.perform(get("/promotion/full-reduction/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1L));
    }

    @Test
    void testCalculateGift() throws Exception {
        SmsFullReductionGift gift = new SmsFullReductionGift();
        gift.setId(1L);
        when(fullReductionGiftService.calculateGift(new BigDecimal("100"))).thenReturn(gift);

        mockMvc.perform(get("/promotion/full-reduction/calculate")
                        .param("orderAmount", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1L));
    }
}
