package com.mimile.mall.controller;

import com.mimile.mall.entity.UmsMemberLevel;
import com.mimile.mall.service.UmsMemberLevelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UmsMemberLevelController.class)
class UmsMemberLevelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UmsMemberLevelService memberLevelService;

    @Test
    void testListLevels() throws Exception {
        when(memberLevelService.list()).thenReturn(Collections.singletonList(new UmsMemberLevel()));

        mockMvc.perform(get("/member/level/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
