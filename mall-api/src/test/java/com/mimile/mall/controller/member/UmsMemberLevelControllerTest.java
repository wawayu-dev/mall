package com.mimile.mall.controller.member;

import com.mimile.mall.controller.member.*;

import com.mimile.mall.entity.member.UmsMemberLevel;
import com.mimile.mall.service.member.UmsMemberLevelService;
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

    @Test
    void testGetDefaultLevel() throws Exception {
        UmsMemberLevel level = new UmsMemberLevel();
        level.setName("银米");
        when(memberLevelService.getDefaultLevel()).thenReturn(level);

        mockMvc.perform(get("/member/level/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("银米"));
    }

    @Test
    void testCalculateLevel() throws Exception {
        UmsMemberLevel level = new UmsMemberLevel();
        level.setName("金米");
        when(memberLevelService.calculateLevel(1000)).thenReturn(level);

        mockMvc.perform(get("/member/level/calculate")
                .param("growthPoint", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("金米"));
    }
}
