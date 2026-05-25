package com.mimile.mall.controller.product;

import com.mimile.mall.common.api.CommonPage;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.product.PmsProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PmsProductController.class)
class PmsProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PmsProductService productService;

    @Test
    void testSearch() throws Exception {
        CommonPage<PmsProduct> page = new CommonPage<>();
        PmsProduct product = new PmsProduct();
        product.setId(1L);
        product.setName("Test Product");
        page.setList(Collections.singletonList(product));

        when(productService.search(eq("Test"), eq(1L), eq(0), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/product/search")
                .param("keyword", "Test")
                .param("categoryId", "1")
                .param("sort", "0")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].name").value("Test Product"));
    }

    @Test
    void testListNew() throws Exception {
        CommonPage<PmsProduct> page = new CommonPage<>();
        page.setList(Collections.emptyList());

        when(productService.listNew(1, 10)).thenReturn(page);

        mockMvc.perform(get("/product/new"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testListPromotion() throws Exception {
        CommonPage<PmsProduct> page = new CommonPage<>();
        page.setList(Collections.emptyList());

        when(productService.listPromotion(1, 10)).thenReturn(page);

        mockMvc.perform(get("/product/promotion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testListHot() throws Exception {
        CommonPage<PmsProduct> page = new CommonPage<>();
        page.setList(Collections.emptyList());

        when(productService.listHot(1, 10)).thenReturn(page);

        mockMvc.perform(get("/product/hot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDetail() throws Exception {
        PmsProduct product = new PmsProduct();
        product.setId(1L);
        product.setName("Test Product");

        when(productService.getProductDetail(1L)).thenReturn(product);

        mockMvc.perform(get("/product/detail/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("Test Product"));
    }
}
