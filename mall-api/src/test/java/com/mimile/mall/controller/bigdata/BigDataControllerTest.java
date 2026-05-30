package com.mimile.mall.controller.bigdata;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mimile.mall.bigdata.BigDataRecommendEvaluator;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.order.OmsCartItemService;
import com.mimile.mall.service.product.PmsProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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
    private ListOperations<String, String> listOperations;

    @MockBean
    private UmsMemberService memberService;

    @MockBean
    private OmsCartItemService cartItemService;

    @MockBean
    private PmsProductService productService;

    @MockBean
    private BigDataRecommendEvaluator recommendEvaluator;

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
        Mockito.when(stringRedisTemplate.opsForList()).thenReturn(listOperations);
        Mockito.when(valueOperations.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);
    }

    @Test
    void uploadBehaviorTest() throws Exception {
        ObjectNode dto = objectMapper.createObjectNode();
        dto.put("eventId", "evt-1");
        dto.put("eventType", "page_view");
        dto.put("behaviorType", 1);
        dto.put("targetId", 1001L);
        dto.put("deviceId", "dev-1");

        // mock kafka send
        Mockito.when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        mockMvc.perform(post("/bigdata/behavior/upload")
                .header("Authorization", "Bearer test-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        verify(kafkaTemplate, times(1)).send(eq("mall_behavior_raw"), anyString(), anyString());
    }

    @Test
    void uploadBehaviorBatchTest() throws Exception {
        ArrayNode arr = objectMapper.createArrayNode();
        ObjectNode e1 = objectMapper.createObjectNode();
        e1.put("eventId", "evt-2");
        e1.put("eventType", "product_click");
        e1.put("targetId", 1001L);
        e1.put("deviceId", "dev-1");
        ObjectNode e2 = objectMapper.createObjectNode();
        e2.put("eventId", "evt-3");
        e2.put("eventType", "add_to_cart");
        e2.put("targetId", 1001L);
        e2.put("deviceId", "dev-1");
        arr.add(e1);
        arr.add(e2);

        Mockito.when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        mockMvc.perform(post("/bigdata/behavior/upload")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(arr)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));

        verify(kafkaTemplate, times(2)).send(eq("mall_behavior_raw"), anyString(), anyString());
    }

    @Test
    void getRecommendProductsTest() throws Exception {
        // mock redis return [1001, 1002]
        Mockito.when(valueOperations.get("recommend:user:1")).thenReturn("[1001, 1002]");

        // mock products
        PmsProduct p1 = new PmsProduct();
        p1.setId(1001L);
        p1.setPublishStatus(1);
        p1.setStock(10); // 有库存

        PmsProduct p2 = new PmsProduct();
        p2.setId(1002L);
        p2.setPublishStatus(1);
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
