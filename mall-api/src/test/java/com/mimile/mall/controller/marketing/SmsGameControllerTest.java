package com.mimile.mall.controller.marketing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mimile.mall.common.api.GameDrawResultDTO;
import com.mimile.mall.entity.marketing.SmsGameConfig;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsGameConfigService;
import com.mimile.mall.service.marketing.SmsGameRecordService;
import com.mimile.mall.service.member.UmsMemberService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SmsGameController.class)
public class SmsGameControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsGameConfigService gameConfigService;

    @MockBean
    private SmsGameRecordService gameRecordService;

    @MockBean
    private UmsMemberService memberService;

    @Autowired
    private ObjectMapper objectMapper;

    private UmsMember testMember;

    @BeforeEach
    void setUp() {
        testMember = new UmsMember();
        testMember.setId(1L);
        testMember.setUsername("testuser");

        Mockito.when(memberService.getCurrentMember(any(String.class))).thenReturn(testMember);
    }

    @Test
    void drawGameTest() throws Exception {
        GameDrawResultDTO resultDTO = new GameDrawResultDTO();
        resultDTO.setIsWin(true);
        resultDTO.setPrizeName("包邮券");

        Mockito.when(gameRecordService.drawPrize(eq(1L), eq(1))).thenReturn(resultDTO);

        mockMvc.perform(post("/game/draw/1")
                .header("Authorization", "Bearer test-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.isWin").value(true))
                .andExpect(jsonPath("$.data.prizeName").value("包邮券"));
    }

    @Test
    void getRecordsTest() throws Exception {
        mockMvc.perform(get("/game/records")
                .header("Authorization", "Bearer test-token")
                .param("pageNum", "1")
                .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void addConfigTest() throws Exception {
        SmsGameConfig config = new SmsGameConfig();
        config.setGameType(1);
        config.setPrizeName("测试奖品");
        config.setProbability(50.0);
        config.setTotalStock(100);
        config.setRemainStock(100);
        config.setStatus(1);

        Mockito.when(gameConfigService.save(any(SmsGameConfig.class))).thenReturn(true);

        mockMvc.perform(post("/game/config")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(config)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void getConfigTest() throws Exception {
        mockMvc.perform(get("/game/config/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
