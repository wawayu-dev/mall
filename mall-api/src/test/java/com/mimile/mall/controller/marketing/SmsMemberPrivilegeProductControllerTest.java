package com.mimile.mall.controller.marketing;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.marketing.SmsMemberPrivilegeProduct;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsMemberPrivilegeProductService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SmsMemberPrivilegeProductController.class)
class SmsMemberPrivilegeProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsMemberPrivilegeProductService privilegeProductService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testListPrivilegeProducts() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);
        member.setLevelId(2L);
        when(memberService.getCurrentMember("Bearer token")).thenReturn(member);

        SmsMemberPrivilegeProduct product = new SmsMemberPrivilegeProduct();
        product.setId(1L);
        product.setProductId(10L);
        product.setPrivilegePrice(new BigDecimal("99.00"));

        CommonPage<SmsMemberPrivilegeProduct> page = new CommonPage<>();
        page.setList(Collections.singletonList(product));

        when(privilegeProductService.listPrivilegeProducts(eq(2L), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/marketing/privilege/list")
                .header("Authorization", "Bearer token")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].productId").value(10L));
    }
}
