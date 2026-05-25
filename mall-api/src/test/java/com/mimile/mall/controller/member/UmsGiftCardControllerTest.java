package com.mimile.mall.controller.member;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.mimile.mall.controller.member.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsGiftCard;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.member.UmsGiftCardService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsGiftCardController.class)
class UmsGiftCardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsGiftCardService giftCardService;
    
    @MockBean
    private UmsMemberService memberService;
    
    private UmsMember mockMember;
    private UmsGiftCard mockGiftCard;

    @BeforeEach
    void setUp() {
        mockMember = new UmsMember();
        mockMember.setId(1L);
        mockMember.setUsername("testuser");
        when(memberService.getCurrentMember(anyString())).thenReturn(mockMember);
        
        mockGiftCard = new UmsGiftCard();
        mockGiftCard.setId(10L);
        mockGiftCard.setCardNo("123456789");
        mockGiftCard.setPassword("abc");
        mockGiftCard.setBalance(new BigDecimal("100.00"));
    }

    @Test
    void testBindGiftCard() throws Exception {
        when(giftCardService.getOne(any(Wrapper.class))).thenReturn(mockGiftCard);
        when(giftCardService.updateById(any(UmsGiftCard.class))).thenReturn(true);

        mockMvc.perform(post("/member/giftCard/bind")
                .header("Authorization", "Bearer mock-token")
                .param("cardNumber", "123456789")
                .param("password", "abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("绑定成功"));
    }

    @Test
    void testListGiftCards() throws Exception {
        when(giftCardService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(mockGiftCard));

        mockMvc.perform(get("/member/giftCard/list")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
    
    @Test
    void testDeductGiftCard() throws Exception {
        mockGiftCard.setMemberId(1L); // already bound
        when(giftCardService.getOne(any(Wrapper.class))).thenReturn(mockGiftCard);
        when(giftCardService.updateById(any(UmsGiftCard.class))).thenReturn(true);

        mockMvc.perform(post("/member/giftCard/deduct")
                .header("Authorization", "Bearer mock-token")
                .param("cardNumber", "123456789")
                .param("amount", "20.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("抵扣成功"));
    }
}
