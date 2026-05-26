package com.mimile.mall.controller.marketing;

import com.mimile.mall.entity.marketing.SmsGroupActivity;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsGroupActivityService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SmsGroupActivityController.class)
class SmsGroupActivityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsGroupActivityService groupActivityService;

    @MockBean
    private UmsMemberService memberService;

    @Test
    void testGetActiveActivities() throws Exception {
        SmsGroupActivity activity = new SmsGroupActivity();
        activity.setId(1L);
        when(groupActivityService.getActiveActivities()).thenReturn(Collections.singletonList(activity));

        mockMvc.perform(get("/promotion/group/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1L));
    }

    @Test
    void testJoinActivity() throws Exception {
        UmsMember member = new UmsMember();
        member.setId(1L);

        when(memberService.getCurrentMember("Bearer token")).thenReturn(member);
        when(groupActivityService.joinActivity(1L, 1L)).thenReturn(true);

        mockMvc.perform(post("/promotion/group/join/1")
                        .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true))
                .andExpect(jsonPath("$.message").value("参团成功"));
    }
}
