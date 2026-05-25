package com.mimile.mall.controller.member;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.mimile.mall.controller.member.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.entity.member.UmsThirdPartyShop;
import com.mimile.mall.service.product.PmsProductService;
import com.mimile.mall.service.member.UmsMemberService;
import com.mimile.mall.service.member.UmsThirdPartyShopService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsThirdPartyShopController.class)
class UmsThirdPartyShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsThirdPartyShopService thirdPartyShopService;
    
    @MockBean
    private UmsMemberService memberService;
    
    @MockBean
    private PmsProductService productService;

    @Autowired
    private ObjectMapper objectMapper;
    
    private UmsMember mockMember;
    private UmsThirdPartyShop mockShop;

    @BeforeEach
    void setUp() {
        mockMember = new UmsMember();
        mockMember.setId(1L);
        mockMember.setUsername("testuser");
        when(memberService.getCurrentMember(anyString())).thenReturn(mockMember);
        
        mockShop = new UmsThirdPartyShop();
        mockShop.setId(100L);
        mockShop.setMemberId(1L);
        mockShop.setName("Test Shop");
    }

    @Test
    void testOpenShop() throws Exception {
        UmsThirdPartyShop shop = new UmsThirdPartyShop();
        shop.setName("New Shop");

        when(thirdPartyShopService.count(any(Wrapper.class))).thenReturn(0L);
        when(thirdPartyShopService.save(any(UmsThirdPartyShop.class))).thenReturn(true);

        mockMvc.perform(post("/member/shop/open")
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(shop)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testGetShopInfo() throws Exception {
        when(thirdPartyShopService.getOne(any(Wrapper.class))).thenReturn(mockShop);
        
        mockMvc.perform(get("/member/shop/info")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("Test Shop"));
    }
    
    @Test
    void testAddProduct() throws Exception {
        when(thirdPartyShopService.getOne(any(Wrapper.class))).thenReturn(mockShop);
        when(productService.save(any(PmsProduct.class))).thenReturn(true);
        
        PmsProduct product = new PmsProduct();
        product.setName("Test Product");
        product.setPrice(new java.math.BigDecimal("99.99"));

        mockMvc.perform(post("/member/shop/product/add")
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
    
    @Test
    void testGetRevenue() throws Exception {
        when(thirdPartyShopService.getOne(any(Wrapper.class))).thenReturn(mockShop);
        
        mockMvc.perform(get("/member/shop/revenue")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(10000.0));
    }
}
