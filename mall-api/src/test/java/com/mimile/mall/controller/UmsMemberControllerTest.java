package com.mimile.mall.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.UmsMember;
import com.mimile.mall.service.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMemberController.class)
class UmsMemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMemberService memberService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRegister() throws Exception {
        UmsMember member = new UmsMember();
        member.setUsername("testuser");
        member.setPassword("123456");

        UmsMember registeredMember = new UmsMember();
        registeredMember.setId(1L);
        registeredMember.setUsername("testuser");

        when(memberService.register(any(UmsMember.class))).thenReturn(registeredMember);

        mockMvc.perform(post("/member/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(member)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("注册成功"));
    }

    @Test
    void testLogin() throws Exception {
        when(memberService.login("testuser", "123456")).thenReturn("real-jwt-token");

        mockMvc.perform(post("/member/login")
                .param("username", "testuser")
                .param("password", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("real-jwt-token"));
    }

    @Test
    void testGetMemberInfo() throws Exception {
        mockMvc.perform(get("/member/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testUpdateMemberInfo() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setNickname("newNickname");

        when(memberService.updateById(any(UmsMember.class))).thenReturn(true);

        mockMvc.perform(put("/member/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(member)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
}
