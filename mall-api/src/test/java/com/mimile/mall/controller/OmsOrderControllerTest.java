package com.mimile.mall.controller;

import com.mimile.mall.entity.OmsOrder;
import com.mimile.mall.service.OmsOrderService;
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

@WebMvcTest(OmsOrderController.class)
class OmsOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OmsOrderService orderService;

    @Test
    void testListOrders() throws Exception {
        when(orderService.list()).thenReturn(Collections.singletonList(new OmsOrder()));

        mockMvc.perform(get("/member/order/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testOrderDetail() throws Exception {
        when(orderService.getById(1L)).thenReturn(new OmsOrder());

        mockMvc.perform(get("/member/order/detail/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testConfirmOrder() throws Exception {
        when(orderService.updateById(any(OmsOrder.class))).thenReturn(true);

        mockMvc.perform(post("/member/order/confirm/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testGetLogistics() throws Exception {
        mockMvc.perform(get("/member/order/logistics/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isString());
    }
}