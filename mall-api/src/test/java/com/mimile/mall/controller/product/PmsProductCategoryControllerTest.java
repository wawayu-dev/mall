package com.mimile.mall.controller.product;

import com.mimile.mall.service.product.PmsProductCategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PmsProductCategoryController.class)
class PmsProductCategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PmsProductCategoryService productCategoryService;

    @Test
    void testTreeList() throws Exception {
        List<Map<String, Object>> mockList = new ArrayList<>();
        Map<String, Object> category = new HashMap<>();
        category.put("id", 1L);
        category.put("name", "Electronics");
        mockList.add(category);

        when(productCategoryService.listWithTree()).thenReturn(mockList);

        mockMvc.perform(get("/productCategory/treeList"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("Electronics"));
    }
}
