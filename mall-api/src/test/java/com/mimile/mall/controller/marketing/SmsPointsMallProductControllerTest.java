package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.marketing.SmsPointsMallProduct;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsPointsMallProductService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SmsPointsMallProductController.class)
class SmsPointsMallProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsPointsMallProductService pointsMallProductService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testListProducts() throws Exception {
        SmsPointsMallProduct product = new SmsPointsMallProduct();
        product.setId(1L);
        product.setItemId(100L);
        product.setPointsRequired(500);

        CommonPage<SmsPointsMallProduct> page = new CommonPage<>();
        page.setList(Collections.singletonList(product));

        when(pointsMallProductService.listProducts(eq(1), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/marketing/points/list")
                .param("type", "1")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].itemId").value(100L));
    }

    @Test
    void testExchange() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        when(memberService.getCurrentMember("Bearer token")).thenReturn(member);

        doNothing().when(pointsMallProductService).exchange(eq(1L), any(UmsMember.class));

        mockMvc.perform(post("/marketing/points/exchange/1")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("兑换成功"));
    }
}
