package com.mimile.mall.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.PmsComment;
import com.mimile.mall.service.PmsCommentService;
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

@WebMvcTest(PmsCommentController.class)
class PmsCommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PmsCommentService commentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testAddComment() throws Exception {
        PmsComment comment = new PmsComment();
        comment.setContent("Great product!");

        when(commentService.save(any(PmsComment.class))).thenReturn(true);

        mockMvc.perform(post("/member/comment/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(comment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testListComments() throws Exception {
        when(commentService.list()).thenReturn(Collections.singletonList(new PmsComment()));

        mockMvc.perform(get("/member/comment/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}