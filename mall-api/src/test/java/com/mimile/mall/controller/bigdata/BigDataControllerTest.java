package com.mimile.mall.controller.bigdata;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.common.api.UserBehaviorDTO;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.product.PmsProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BigDataController.class)
public class BigDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private KafkaTemplate<String, String> kafkaTemplate;

    @MockBean
    private StringRedisTemplate stringRedisTemplate;

    @MockBean
    private ValueOperations<String, String> valueOperations;

    @MockBean
    private UmsMemberService memberService;

    @MockBean
    private PmsProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private UmsMember testMember;

    @BeforeEach
    void setUp() {
        testMember = new UmsMember();
        testMember.setId(1L);
        testMember.setUsername("testuser");

        Mockito.when(memberService.getCurrentMember(any(String.class))).thenReturn(testMember);
        Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void uploadBehaviorTest() throws Exception {
        UserBehaviorDTO dto = new UserBehaviorDTO();
        dto.setBehaviorType(1);
        dto.setTargetId(1001L);

        // mock kafka send
        Mockito.when(kafkaTemplate.send(any(String.class), any(String.class))).thenReturn(null);

        mockMvc.perform(post("/bigdata/behavior/upload")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void getRecommendProductsTest() throws Exception {
        // mock redis return [1001, 1002]
        Mockito.when(valueOperations.get("recommend:user:1")).thenReturn("[1001, 1002]");

        // mock products
        PmsProduct p1 = new PmsProduct();
        p1.setId(1001L);
        p1.setStock(10); // 有库存

        PmsProduct p2 = new PmsProduct();
        p2.setId(1002L);
        p2.setStock(0); // 无库存，应该被过滤

        Mockito.when(productService.listByIds(any())).thenReturn(Arrays.asList(p1, p2));

        mockMvc.perform(get("/bigdata/recommend")
                .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(1001));
    }
}
