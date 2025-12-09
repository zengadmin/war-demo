package com.rq.satellite.module.bq.controller.admin.command;

import com.baomidou.lock.annotation.Lock4j;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.constant.LockConstants;
import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.service.deduce.service.DeduceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "推演 - 回合阶段控制")
@RestController("deduceRoundStageController")
@RequestMapping("/deduce/roundStage")
public class DeduceRoundStageController {

    @Resource
    private DeduceService deduceService;

    @PostMapping("/confirmStage")
    @Operation(summary = "阶段确认")
    @Lock4j(name = LockConstants.PROCESS_LOCK, keys = "#deduceProcessDTO.processId")
    public CommonResult confirmStage(@RequestBody DeduceProcessDTO deduceProcessDTO) {
        deduceService.confirmStage(deduceProcessDTO);
        return CommonResult.success();
    }
}
