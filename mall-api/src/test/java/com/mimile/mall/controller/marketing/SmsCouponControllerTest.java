package com.mimile.mall.controller.marketing;

import com.mimile.mall.controller.marketing.*;

import com.mimile.mall.entity.marketing.SmsCouponHistory;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsCouponService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SmsCouponController.class)
class SmsCouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsCouponService couponService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testAddCoupon() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setNickname("testuser");
        
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);
        doNothing().when(couponService).add(1L, 1L, "testuser");

        mockMvc.perform(post("/member/coupon/add/1")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true))
                .andExpect(jsonPath("$.message").value("领取成功"));
    }

    @Test
    void testListCoupons() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);
        
        SmsCouponHistory history = new SmsCouponHistory();
        history.setCouponId(1L);
        when(couponService.listHistory(1L, null)).thenReturn(Collections.singletonList(history));

        mockMvc.perform(get("/member/coupon/list")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].couponId").value(1L));
    }
}