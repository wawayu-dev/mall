package com.mimile.mall.controller.marketing;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mimile.mall.common.api.CommonResult;
import com.mimile.mall.common.api.GameDrawResultDTO;
import com.mimile.mall.entity.marketing.SmsGameConfig;
import com.mimile.mall.entity.marketing.SmsGameRecord;
import com.mimile.mall.entity.member.UmsMember;
import com.mimile.mall.service.marketing.SmsGameConfigService;
import com.mimile.mall.service.marketing.SmsGameRecordService;
import com.mimile.mall.service.member.UmsMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "SmsGameController", description = "推广小游戏管理")
@RequestMapping("/game")
public class SmsGameController {

    @Autowired
    private SmsGameConfigService gameConfigService;

    @Autowired
    private SmsGameRecordService gameRecordService;

    @Autowired
    private UmsMemberService memberService;

    @Operation(summary = "抽奖接口 (1-摇一摇, 2-刮刮卡, 3-砸金蛋)")
    @PostMapping("/draw/{gameType}")
    public CommonResult<GameDrawResultDTO> draw(@RequestHeader("Authorization") String token,
                                                @PathVariable("gameType") Integer gameType) {
        UmsMember member = memberService.getCurrentMember(token);
        if (member == null) {
            return CommonResult.unauthorized(null);
        }
        GameDrawResultDTO result = gameRecordService.drawPrize(member.getId(), gameType);
        return CommonResult.success(result);
    }

    @Operation(summary = "获取当前用户的中奖记录")
    @GetMapping("/records")
    public CommonResult<Page<SmsGameRecord>> getRecords(@RequestHeader("Authorization") String token,
                                                        @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        UmsMember member = memberService.getCurrentMember(token);
        if (member == null) {
            return CommonResult.unauthorized(null);
        }
        Page<SmsGameRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SmsGameRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsGameRecord::getMemberId, member.getId())
                .orderByDesc(SmsGameRecord::getCreateTime);
        return CommonResult.success(gameRecordService.page(page, wrapper));
    }

    @Operation(summary = "配置抽奖概率及奖品 (管理员或系统使用)")
    @PostMapping("/config")
    public CommonResult<Boolean> addConfig(@RequestBody SmsGameConfig config) {
        return CommonResult.success(gameConfigService.save(config));
    }

    @Operation(summary = "获取指定游戏的配置")
    @GetMapping("/config/{gameType}")
    public CommonResult<List<SmsGameConfig>> getConfig(@PathVariable("gameType") Integer gameType) {
        LambdaQueryWrapper<SmsGameConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SmsGameConfig::getGameType, gameType);
        return CommonResult.success(gameConfigService.list(wrapper));
    }
}
