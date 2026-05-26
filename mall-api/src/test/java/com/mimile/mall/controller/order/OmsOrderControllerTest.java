package com.mimile.mall.controller.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.order.OmsOrder;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.order.OmsOrderService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OmsOrderController.class)
class OmsOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OmsOrderService orderService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testListOrders() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        OmsOrder order = new OmsOrder();
        order.setId(1001L);
        order.setStatus(0);
        when(orderService.list(1L, -1, 1, 10)).thenReturn(Collections.singletonList(order));

        mockMvc.perform(get("/order/list")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("status", "-1")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1001L));
    }

    @Test
    void testOrderDetail() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        OmsOrder order = new OmsOrder();
        order.setId(1001L);
        when(orderService.detail(1001L, 1L)).thenReturn(order);

        mockMvc.perform(get("/order/detail/1001")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1001L));
    }

    @Test
    void testCancelOrder() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        doNothing().when(orderService).cancelOrder(1001L, 1L);

        mockMvc.perform(put("/order/cancel/1001")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("取消成功"));
    }

    @Test
    void testDeleteOrder() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        doNothing().when(orderService).deleteOrder(1001L, 1L);

        mockMvc.perform(delete("/order/delete/1001")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    void testConfirmReceive() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        doNothing().when(orderService).confirmReceive(1001L, 1L);

        mockMvc.perform(post("/order/confirmReceive/1001")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("确认收货成功"));
    }

    @Test
    void testGetLogistics() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        when(orderService.getLogistics(1001L, 1L)).thenReturn(Collections.singletonMap("deliveryCompany", "顺丰快递"));

        mockMvc.perform(get("/order/logistics/1001")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.deliveryCompany").value("顺丰快递"));
    }

    @Test
    void testUpdateDeliveryMethod() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        doNothing().when(orderService).updateDeliveryMethod(1001L, 1L, "顺丰快递");

        mockMvc.perform(put("/order/updateDelivery/1001")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("deliveryCompany", "顺丰快递"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新配送方式成功"));
    }

    @Test
    void testPayOrder() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        doNothing().when(orderService).payOrder(1001L, 1L, 1, null);

        mockMvc.perform(post("/order/pay/1001")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("payType", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("支付成功"));
    }

    @Test
    void testShipOrder() throws Exception {
        doNothing().when(orderService).shipOrder(1001L, "顺丰快递", "SF123456789");

        mockMvc.perform(post("/order/ship/1001")
                .param("deliveryCompany", "顺丰快递")
                .param("deliverySn", "SF123456789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("发货成功"));
    }

    @Test
    void testGenerateOrder() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        OmsOrder order = new OmsOrder();
        order.setId(1002L);
        when(orderService.generateOrder(1L, java.util.Arrays.asList(10L, 11L))).thenReturn(order);

        mockMvc.perform(post("/order/generateOrder")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("cartItemIds", "10,11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1002L));
    }
}