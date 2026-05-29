package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.product.PmsProduct;
import com.mimile.mall.service.product.PmsProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AdminProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PmsProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetList() throws Exception {
        Page<PmsProduct> page = new Page<>();
        List<PmsProduct> list = new ArrayList<>();
        PmsProduct product = new PmsProduct();
        product.setId(1L);
        product.setName("Test Product");
        list.add(product);
        page.setRecords(list);
        page.setTotal(1);

        Mockito.when(productService.page(any(Page.class), any())).thenReturn(page);

        mockMvc.perform(get("/admin/product/list")
                .param("pageNum", "1")
                .param("pageSize", "10")
                .param("keyword", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].id").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("Test Product"));
    }

    @Test
    void testCreate() throws Exception {
        PmsProduct product = new PmsProduct();
        product.setName("New Product");

        Mockito.when(productService.save(any())).thenReturn(true);

        mockMvc.perform(post("/admin/product/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testUpdate() throws Exception {
        PmsProduct product = new PmsProduct();
        product.setName("Updated Product");

        Mockito.when(productService.updateById(any())).thenReturn(true);

        mockMvc.perform(post("/admin/product/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testDelete() throws Exception {
        Mockito.when(productService.removeById(1L)).thenReturn(true);

        mockMvc.perform(post("/admin/product/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testUpdatePublishStatus() throws Exception {
        Mockito.when(productService.updateBatchById(any())).thenReturn(true);

        mockMvc.perform(post("/admin/product/update/publishStatus")
                .param("ids", "1,2,3")
                .param("publishStatus", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testUpdateNewStatus() throws Exception {
        Mockito.when(productService.updateBatchById(any())).thenReturn(true);

        mockMvc.perform(post("/admin/product/update/newStatus")
                .param("ids", "1,2,3")
                .param("newStatus", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testUpdateRecommandStatus() throws Exception {
        Mockito.when(productService.updateBatchById(any())).thenReturn(true);

        mockMvc.perform(post("/admin/product/update/recommandStatus")
                .param("ids", "1,2,3")
                .param("recommandStatus", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
}
