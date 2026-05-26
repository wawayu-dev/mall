package com.mimile.mall.controller.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.order.OmsCartItem;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.order.OmsCartItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OmsCartItemController.class)
class OmsCartItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OmsCartItemService cartItemService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testAddCartItem() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setNickname("TestUser");
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        OmsCartItem cartItem = new OmsCartItem();
        cartItem.setProductId(100L);
        cartItem.setQuantity(2);

        OmsCartItem addedItem = new OmsCartItem();
        addedItem.setId(10L);
        addedItem.setProductId(100L);
        addedItem.setQuantity(2);
        addedItem.setMemberId(1L);

        when(cartItemService.add(any(OmsCartItem.class), eq(1L))).thenReturn(addedItem);

        mockMvc.perform(post("/cart/add")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cartItem)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(10L));
    }

    @Test
    void testListCartItems() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        OmsCartItem cartItem = new OmsCartItem();
        cartItem.setId(10L);
        cartItem.setProductId(100L);
        when(cartItemService.list(1L)).thenReturn(Collections.singletonList(cartItem));

        mockMvc.perform(get("/cart/list")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(10L));
    }

    @Test
    void testUpdateQuantity() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        when(cartItemService.updateQuantity(10L, 1L, 5)).thenReturn(true);

        mockMvc.perform(put("/cart/update/quantity")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("id", "10")
                .param("quantity", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testDeleteCartItems() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        when(cartItemService.delete(Arrays.asList(10L, 11L), 1L)).thenReturn(2);

        mockMvc.perform(post("/cart/delete")
                .header("Authorization", "Bearer valid-jwt-token")
                .param("ids", "10,11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(2));
    }

    @Test
    void testClearCart() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        when(cartItemService.clear(1L)).thenReturn(1);

        mockMvc.perform(post("/cart/clear")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(1));
    }
}
