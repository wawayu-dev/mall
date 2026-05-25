package com.mimile.mall.controller.member;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsMessage;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.member.UmsMessageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMessageController.class)
class UmsMessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMessageService messageService;

    @MockBean
    private UmsMemberService memberService;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        UmsMember mockMember = new UmsMember();
        mockMember.setId(1L);
        when(memberService.getCurrentMember(anyString())).thenReturn(mockMember);
    }

    @Test
    void testListMessages() throws Exception {
        when(messageService.listMessages(anyLong(), any(), anyInt(), anyInt()))
                .thenReturn(Collections.singletonList(new UmsMessage()));

        mockMvc.perform(get("/member/message/list")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testMarkAsRead() throws Exception {
        when(messageService.markAsRead(anyLong(), anyLong())).thenReturn(true);

        mockMvc.perform(put("/member/message/read/1")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testDeleteMessage() throws Exception {
        when(messageService.deleteMessage(anyLong(), anyLong())).thenReturn(true);

        mockMvc.perform(delete("/member/message/delete/1")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testSendMessage() throws Exception {
        UmsMessage msg = new UmsMessage();
        msg.setMemberId(1L);
        msg.setTitle("Test Title");
        msg.setContent("Test Content");

        mockMvc.perform(post("/member/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(msg)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value("发送成功"));
    }
}