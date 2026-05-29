package com.mimile.mall.controller.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.product.PmsComment;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.product.PmsCommentService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PmsCommentController.class)
class PmsCommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PmsCommentService commentService;

    @MockBean
    private UmsMemberService memberService;

    @MockBean
    private io.minio.MinioClient minioClient;

    @Test
    void testAddComment() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        PmsComment comment = new PmsComment();
        comment.setProductId(1001L);
        comment.setStar(5);
        comment.setContent("非常好的商品！");

        doNothing().when(commentService).addComment(any(PmsComment.class), any(Long.class));

        mockMvc.perform(post("/product/comment/add")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(comment)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("评价成功，已赠送积分"));
    }

    @Test
    void testListComments() throws Exception {
        PmsComment comment = new PmsComment();
        comment.setProductId(1001L);
        comment.setContent("非常好的商品！");

        when(commentService.listByProduct(1001L, 1, 10)).thenReturn(Collections.singletonList(comment));

        mockMvc.perform(get("/product/comment/list/1001")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].content").value("非常好的商品！"));
    }

    @Test
    void testUploadPic() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer valid-jwt-token")).thenReturn(member);

        MockMultipartFile file = new MockMultipartFile("file", "test.jpg", "image/jpeg", "test image content".getBytes());

        mockMvc.perform(multipart("/product/comment/uploadPic")
                .file(file)
                .header("Authorization", "Bearer valid-jwt-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("图片上传成功"));
    }
}