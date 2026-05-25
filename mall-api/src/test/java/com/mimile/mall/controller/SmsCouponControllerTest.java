package com.mimile.mall.controller;

import com.mimile.mall.entity.SmsCouponHistory;
import com.mimile.mall.service.SmsCouponHistoryService;
import com.mimile.mall.service.SmsCouponService;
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

@WebMvcTest(SmsCouponController.class)
class SmsCouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsCouponService couponService;

    @MockBean
    private SmsCouponHistoryService couponHistoryService;

    @Test
    void testAddCoupon() throws Exception {
        when(couponHistoryService.save(any(SmsCouponHistory.class))).thenReturn(true);

        mockMvc.perform(post("/member/coupon/add/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testListCoupons() throws Exception {
        when(couponHistoryService.list()).thenReturn(Collections.singletonList(new SmsCouponHistory()));

        mockMvc.perform(get("/member/coupon/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}