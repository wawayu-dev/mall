package com.mimile.mall.controller.admin;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.entity.product.PmsProductCategory;
import com.mimile.mall.service.product.PmsProductCategoryService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminProductCategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AdminProductCategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PmsProductCategoryService productCategoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testTreeList() throws Exception {
        List<Map<String, Object>> treeList = new ArrayList<>();
        Map<String, Object> node = new HashMap<>();
        node.put("id", 1L);
        node.put("name", "Test Category");
        treeList.add(node);

        Mockito.when(productCategoryService.listWithTree()).thenReturn(treeList);

        mockMvc.perform(get("/admin/productCategory/treeList"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Test Category"));
    }

    @Test
    void testCreate() throws Exception {
        PmsProductCategory category = new PmsProductCategory();
        category.setName("New Category");
        
        Mockito.when(productCategoryService.save(Mockito.any())).thenReturn(true);

        mockMvc.perform(post("/admin/productCategory/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(category)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testUpdate() throws Exception {
        PmsProductCategory category = new PmsProductCategory();
        category.setName("Updated Category");

        Mockito.when(productCategoryService.updateById(Mockito.any())).thenReturn(true);

        mockMvc.perform(post("/admin/productCategory/update/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(category)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void testDelete() throws Exception {
        Mockito.when(productCategoryService.removeById(1L)).thenReturn(true);

        mockMvc.perform(post("/admin/productCategory/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }
}
