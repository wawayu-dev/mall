package com.mimile.mall.controller.member;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMemberAddress;
import com.mimile.mall.service.member.UmsMemberAddressService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMemberAddressController.class)
class UmsMemberAddressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UmsMemberAddressService addressService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testAddAddress() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        UmsMemberAddress address = new UmsMemberAddress();
        address.setReceiverName("John Doe");
        address.setPhone("1234567890");

        when(addressService.add(any(UmsMemberAddress.class))).thenReturn(1);

        mockMvc.perform(post("/member/address/add")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("添加成功"));
    }

    @Test
    void testDeleteAddress() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);
        
        when(addressService.delete(1L, 1L)).thenReturn(1);

        mockMvc.perform(delete("/member/address/delete/1")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    void testUpdateAddress() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        UmsMemberAddress address = new UmsMemberAddress();
        address.setReceiverName("Jane Doe");

        when(addressService.update(eq(1L), any(UmsMemberAddress.class))).thenReturn(1);

        mockMvc.perform(put("/member/address/update/1")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("修改成功"));
    }

    @Test
    void testListAddresses() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        UmsMemberAddress address = new UmsMemberAddress();
        address.setReceiverName("Jane Doe");
        when(addressService.list(1L)).thenReturn(Collections.singletonList(address));

        mockMvc.perform(get("/member/address/list")
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
