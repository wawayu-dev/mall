package com.mimile.mall.controller.marketing;

import com.mimile.mall.entity.marketing.SmsFlashPromotion;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsFlashPromotionService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SmsFlashPromotionController.class)
class SmsFlashPromotionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsFlashPromotionService flashPromotionService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testGetActivePromotions() throws Exception {
        SmsFlashPromotion promotion = new SmsFlashPromotion();
        promotion.setId(1L);
        when(flashPromotionService.getActivePromotions()).thenReturn(Collections.singletonList(promotion));

        mockMvc.perform(get("/promotion/flash/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1L));
    }

    @Test
    void testDoSecKill() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);

        when(memberService.getCurrentMember("Bearer token")).thenReturn(member);
        when(flashPromotionService.doSecKill(1L, 1L)).thenReturn(true);

        mockMvc.perform(post("/promotion/flash/seckill/1")
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true))
                .andExpect(jsonPath("$.message").value("抢购成功"));
    }
}
