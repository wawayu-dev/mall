package com.mimile.mall.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.UmsMemberAddress;
import com.mimile.mall.service.UmsMemberAddressService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMemberAddressController.class)
class UmsMemberAddressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMemberAddressService memberAddressService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAddAddress() throws Exception {
        UmsMemberAddress address = new UmsMemberAddress();
        address.setReceiverName("Test Name");

        when(memberAddressService.save(any(UmsMemberAddress.class))).thenReturn(true);

        mockMvc.perform(post("/member/address/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testDeleteAddress() throws Exception {
        when(memberAddressService.removeById(1L)).thenReturn(true);

        mockMvc.perform(delete("/member/address/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testUpdateAddress() throws Exception {
        UmsMemberAddress address = new UmsMemberAddress();
        address.setId(1L);

        when(memberAddressService.updateById(any(UmsMemberAddress.class))).thenReturn(true);

        mockMvc.perform(put("/member/address/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(address)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testListAddresses() throws Exception {
        when(memberAddressService.list()).thenReturn(Collections.singletonList(new UmsMemberAddress()));

        mockMvc.perform(get("/member/address/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
