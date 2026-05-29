package com.mimile.mall.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.entity.member.UmsThirdPartyShop;
import com.mimile.mall.service.member.UmsThirdPartyShopService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminShopController.class)
class AdminShopControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsThirdPartyShopService shopService;

    @Test
    void testList() throws Exception {
        Page<UmsThirdPartyShop> page = new Page<>();
        UmsThirdPartyShop shop = new UmsThirdPartyShop();
        shop.setId(1L);
        shop.setName("Test Shop");
        page.setRecords(Collections.singletonList(shop));

        when(shopService.page(any(), any())).thenReturn(page);

        mockMvc.perform(get("/admin/shop/list")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list[0].name").value("Test Shop"));
    }

    @Test
    void testUpdateStatus() throws Exception {
        when(shopService.updateById(any())).thenReturn(true);

        mockMvc.perform(post("/admin/shop/updateStatus/1")
                .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
