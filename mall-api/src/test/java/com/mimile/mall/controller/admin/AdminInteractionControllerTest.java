package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.member.UmsMessage;
import com.mimile.mall.entity.product.PmsComment;
import com.mimile.mall.service.member.UmsMessageService;
import com.mimile.mall.service.product.PmsCommentService;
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

@WebMvcTest(AdminInteractionController.class)
class AdminInteractionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMessageService messageService;

    @MockBean
    private PmsCommentService commentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSendMessage() throws Exception {
        UmsMessage message = new UmsMessage();
        message.setTitle("System Notice");
        message.setContent("Hello World");

        when(messageService.save(any())).thenReturn(true);

        mockMvc.perform(post("/admin/interaction/message/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(message)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testListComments() throws Exception {
        Page<PmsComment> page = new Page<>();
        PmsComment comment = new PmsComment();
        comment.setId(1L);
        comment.setContent("Great product!");
        page.setRecords(Collections.singletonList(comment));

        when(commentService.page(any(), any())).thenReturn(page);

        mockMvc.perform(get("/admin/interaction/comment/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].content").value("Great product!"));
    }
}
