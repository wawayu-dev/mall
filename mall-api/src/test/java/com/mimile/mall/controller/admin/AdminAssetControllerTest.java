package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.marketing.SmsCoupon;
import com.mimile.mall.entity.member.UmsGiftCard;
import com.mimile.mall.service.marketing.SmsCouponService;
import com.mimile.mall.service.member.UmsGiftCardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminAssetController.class)
class AdminAssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsCouponService couponService;

    @MockBean
    private UmsGiftCardService giftCardService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testListCoupons() throws Exception {
        Page<SmsCoupon> page = new Page<>();
        SmsCoupon coupon = new SmsCoupon();
        coupon.setId(1L);
        coupon.setName("New Year Coupon");
        page.setRecords(Collections.singletonList(coupon));

        when(couponService.page(any(), any())).thenReturn(page);

        mockMvc.perform(get("/admin/asset/coupon/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].name").value("New Year Coupon"));
    }

    @Test
    void testCreateCoupon() throws Exception {
        SmsCoupon coupon = new SmsCoupon();
        coupon.setName("New Year Coupon");

        when(couponService.save(any())).thenReturn(true);

        mockMvc.perform(post("/admin/asset/coupon/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(coupon)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
