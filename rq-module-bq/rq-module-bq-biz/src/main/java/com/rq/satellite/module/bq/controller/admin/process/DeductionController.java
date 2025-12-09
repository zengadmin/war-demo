package com.rq.satellite.module.bq.controller.admin.process;

import cn.hutool.core.util.StrUtil;
import com.baomidou.lock.annotation.Lock4j;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.constant.LockConstants;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.fs.FsSearchInfoVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.cache.service.DeduceCommandCacheService;
import com.rq.satellite.module.bq.engine.cache.service.DeductionCacheService;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.StageCacheDTO;
import com.rq.satellite.module.bq.engine.service.DeductionRoundStageService;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import com.rq.satellite.module.bq.enums.CampEnum;
import com.rq.satellite.module.bq.enums.WebsocketCodeEnum;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.service.DeduceService;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import com.rq.satellite.module.bq.service.process.DeductionService;
import com.rq.satellite.module.bq.service.process.ProcessSeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 推演")
@RestController
@RequestMapping("/bq/deduction")
@Validated
public class DeductionController {

    @Resource
    private PushService pushService;
    @Resource
    private ProcessSeatService processSeatService;
    @Resource
    private DeductionRoundStageService deductionRoundStageService;
    @Resource
    private StageRoundService stageRoundService;
    @Resource
    private DeductionCacheService deductionCacheService;
    @Resource
    private DeduceCommandCacheService deduceCommandCacheService;
    @Resource
    private DeductionService deductionService;
    @Resource
    private DeduceService deduceService;


    @GetMapping("/start")
    @Operation(summary = "开始推演")
    @Lock4j(name = LockConstants.PROCESS_LOCK, keys = "#processId")
    public CommonResult<Boolean> start(Long processId) {
        deductionService.start(processId);
        return CommonResult.success(Boolean.TRUE);
    }

    @PostMapping("/gmSwitchStage")
    @Operation(summary = "导调员强制切换阶段")
    @Lock4j(name = LockConstants.PROCESS_LOCK, keys = "#deduceProcessDTO.processId")
    public CommonResult<Boolean> gmSwitchStage(@RequestBody DeduceProcessDTO deduceProcessDTO) {
        deductionRoundStageService.gmSwitchStage(deduceProcessDTO);
//        pushStageAndRound(deduceProcessDTO);
        return CommonResult.success(Boolean.TRUE);
    }

    @PostMapping("/gmSwitchRound")
    @Operation(summary = "导调员强制切换回合")
    @Lock4j(name = LockConstants.PROCESS_LOCK, keys = "#deduceProcessDTO.processId")
    public CommonResult<Boolean> gmSwitchRound(@RequestBody DeduceProcessDTO deduceProcessDTO) {
        deduceService.gmSwitchRound(deduceProcessDTO);
//        pushStageAndRound(deduceProcessDTO);
        return CommonResult.success(Boolean.TRUE);
    }

    private void pushStageAndRound(DeduceProcessDTO deduceProcessDTO) {
        DeductionCacheDTO deduction = deductionCacheService.getDeduction(deduceProcessDTO.getProcessId(),
                deduceProcessDTO.getDeductionType());
        if(deduction==null){
            return;
        }
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(deduction.getProcessId());
        pushDTO.setMapType(deduction.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(CampEnum.RED.getCode());
        campCodeList.add(CampEnum.BLUE.getCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        pushDTO.setPushData(deduction);
        pushDTO.setPushCode(WebsocketCodeEnum.STAGE_ROUND.getCode());
        pushService.pushData(pushDTO);
    }

    @GetMapping("/getCurrentDeduction")
    @Operation(summary = "当前推演信息")
    public CommonResult<DeductionCacheDTO> getCurrentDeduction(Long processId, String deductionType) {
        DeductionCacheDTO deductionCacheDTO = stageRoundService.getCurrentDeduction(processId, deductionType);
        return CommonResult.success(deductionCacheDTO);
    }

    @GetMapping("/getCurrentRound")
    @Operation(summary = "当前回合信息")
    public CommonResult<RoundCacheDTO> getCurrentRound(Long processId, String deductionType) {
        RoundCacheDTO roundCacheDTO = deduceService.getCurrentRound(processId, deductionType);
        return CommonResult.success(roundCacheDTO);
    }

    @GetMapping("/getCurrentStage")
    @Operation(summary = "当前阶段信息")
    public CommonResult<StageCacheDTO> getCurrentStage(Long processId, String deductionType) {
        StageCacheDTO stageCacheDTO = stageRoundService.getCurrentStage(processId, deductionType);
        return CommonResult.success(stageCacheDTO);
    }

    @GetMapping("/joinSeat")
    @Operation(summary = "加入席位")
    public CommonResult<Void> joinSeat(Long seatId, Long processId) {
        processSeatService.joinSeat(seatId, processId);
        return CommonResult.success();
    }

    @GetMapping("/getSearchChess")
    @Operation(summary = "获取侦查到的棋子")
    public CommonResult<List<ProcessChessRespVO>> getSearchChess(Long processId, String mapType, String campCode) {
       List<ProcessChessDO> list =  deductionService.getSearchChess(processId, mapType,campCode);
        return success(BeanUtils.toBean(list, ProcessChessRespVO.class));
    }

    /**
     * 获取命令列表
     *
     * @param processId 进程id
     * @param deductionType 推演地图类型
     * @param roundId 回合id
     * @return
     */
    @GetMapping("/cmdList")
    @Valid
    public CommonResult<List<BaseCmdParam>> getCommandList(@NotNull(message = "进程id不能为空") @RequestParam Long processId,
                                                           @NotEmpty(message = "地图类型不能为空") @RequestParam String deductionType,
                                                           @NotEmpty(message = "回合id不能为空") @RequestParam String roundId,
                                                           String campCode) {
        List<BaseCmdParam> commandList = deduceCommandCacheService.getCommandList(processId, deductionType, roundId);
        if (StrUtil.isNotBlank(campCode) && commandList != null && !commandList.isEmpty()) {
            commandList = commandList.stream().filter(command -> campCode.equals(command.getCampCode()))
                    .collect(Collectors.toList());
        }
        return CommonResult.success(commandList);
    }


    @PostMapping("/endProcess")
    @Operation(summary = "结束进程")
    @Lock4j(name = LockConstants.PROCESS_LOCK, keys = "#processId")
    public CommonResult<Void> endProcess(@RequestParam Long processId) {
        deductionService.endProcess(processId);
        return CommonResult.success();
    }



    @GetMapping("/getSearchFs")
    @Operation(summary = "获取侦查到的fs值")
    public CommonResult<FsSearchInfoVO> getSearchFs(Long processId, String mapType, String campCode) {
        FsSearchInfoVO data =  deductionService.getSearchFs(processId, mapType,campCode);
        return success(data);
    }

}
