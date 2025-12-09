package com.rq.satellite.module.bq.controller.admin.command;


import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.command.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdSendService;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.process.ProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@Tag(name = "推演 - 命令下达")
@RestController("deduceCommandController")
@RequestMapping("/deduce/command")
public class DeduceCommandController {

    @Resource
    private CmdSendService cmdTaskService;
    @Resource
    private StageRoundService stageRoundService;
    @Resource
    private ProcessService processService;
    @Resource
    private ProcessChessService processChessService;

    @PostMapping("/sendMoveCmd")
    @Operation(summary = "下达zs机动命令")
    public CommonResult sendMoveCmd(@RequestBody MoveParamVO moveParamVO) {
        moveParamVO.setCmdCode(CmdCodeEnums.ZS_CMD_MOVE.getCode());
        setBaseParam(moveParamVO);
        return cmdTaskService.sendCmd(moveParamVO);
    }

    @PostMapping("/sendArtilleryCmd")
    @Operation(summary = "下达炮击命令")
    public CommonResult sendAttackCmd(@RequestBody ArtilleryParamVO artilleryParamVO) {
        artilleryParamVO.setCmdCode(CmdCodeEnums.ZS_CMD_ARTILLERY.getCode());
        setBaseParam(artilleryParamVO);
        return cmdTaskService.sendCmd(artilleryParamVO);
    }
    @PostMapping("/sendLightWeaponCmd")
    @Operation(summary = "下达轻武器攻击命令")
    public CommonResult sendLightWeaponCmd(@RequestBody LightWeaponParamVO lightWeaponParamVO) {
        lightWeaponParamVO.setCmdCode(CmdCodeEnums.ZS_CMD_LIGHT_WEAPON_FIRE.getCode());
        setBaseParam(lightWeaponParamVO);
        return cmdTaskService.sendCmd(lightWeaponParamVO);
    }

    @PostMapping("/sendHeavyWeaponCmd")
    @Operation(summary = "下达重武器攻击命令")
    public CommonResult sendHeavyWeaponCmd(@RequestBody LightWeaponParamVO lightWeaponParamVO) {
        lightWeaponParamVO.setCmdCode(CmdCodeEnums.ZS_CMD_HEAVY_WEAPON_FIRE.getCode());
        setBaseParam(lightWeaponParamVO);
        return cmdTaskService.sendCmd(lightWeaponParamVO);
    }


    @PostMapping("/sendAssaultCmd")
    @Operation(summary = "下达突击命令")
    public CommonResult sendAssaultCmd(@RequestBody AssaultParamVO paramVO) {
        paramVO.setCmdCode(CmdCodeEnums.ZS_CMD_ASSAULT.getCode());
        setBaseParam(paramVO);
        return cmdTaskService.sendCmd(paramVO);
    }

    @PostMapping("/sendStateTransitionCmd")
    @Operation(summary = "下达状态转化命令")
    public CommonResult sendStateTransitionCmd(@RequestBody StateTransitionParamVO paramVO) {
        paramVO.setCmdCode(CmdCodeEnums.ZS_CMD_STATE_TRANSITION.getCode());
        setBaseParam(paramVO);
        return cmdTaskService.sendCmd(paramVO);
    }

    @PostMapping("/sendZyMoveCmd")
    @Operation(summary = "下达zy机动命令")
    public CommonResult sendZyMoveCmd(@RequestBody MoveParamVO moveParamVO) {
        moveParamVO.setCmdCode(CmdCodeEnums.ZY_CMD_MOVE.getCode());
        setBaseParam(moveParamVO);
        return cmdTaskService.sendCmd(moveParamVO);
    }


    @PostMapping("/sendDirectFireCmd")
    @Operation(summary = "下达直瞄射击命令")
    public CommonResult sendDirectFireCmd(@RequestBody DirectFireParamVO directFireParamVO) {
        directFireParamVO.setCmdCode(CmdCodeEnums.ZY_CMD_DIRECT_FIRE.getCode());
        setBaseParam(directFireParamVO);
        return cmdTaskService.sendCmd(directFireParamVO);
    }

    @PostMapping("/sendIndirectFireCmd")
    @Operation(summary = "下达间瞄攻击命令")
    public CommonResult sendIndirectFireCmd(@RequestBody IndirectFireParamVO indirectFireParamVO) {
        indirectFireParamVO.setCmdCode(CmdCodeEnums.ZY_CMD_INDIRECT_FIRE.getCode());
        setBaseParam(indirectFireParamVO);
        return cmdTaskService.sendCmd(indirectFireParamVO);
    }

    @PostMapping("/sendLongRangeArtilleryCmd")
    @Operation(summary = "下达远程炮兵打击命令")
    public CommonResult sendLongRangeArtilleryCmd(@RequestBody LongRangeArtilleryParamVO param) {
        param.setCmdCode(CmdCodeEnums.ZY_CMD_LONG_RANGE_ARTILLERY.getCode());
        setBaseParam(param);
        return cmdTaskService.sendCmd(param);
    }

    @PostMapping("/sendBombingCmd")
    @Operation(summary = "下达轰炸命令")
    public CommonResult sendBombingCmd(@RequestBody BombingParamVO bombingParamVO) {
        bombingParamVO.setCmdCode(CmdCodeEnums.ZY_CMD_BOMBING.getCode());
        setBaseParam(bombingParamVO);
        return cmdTaskService.sendCmd(bombingParamVO);
    }

    @PostMapping("/sendUavMonitorCmd")
    @Operation(summary = "下达无人机监测命令")
    public CommonResult sendUavMonitorCmd(@RequestBody UavMonitorParamVO uavMonitorParamVO) {
        uavMonitorParamVO.setCmdCode(uavMonitorParamVO.getCmdCode());
        setBaseParam(uavMonitorParamVO);
        return cmdTaskService.sendCmd(uavMonitorParamVO);
    }

    @PostMapping("/sendUavReconnaissanceCmd")
    @Operation(summary = "下达无人机侦察命令")
    public CommonResult sendUavMonitorCmd(@RequestBody UavReconnaissanceParamVO paramVO) {
        paramVO.setCmdCode(CmdCodeEnums.ZY_CMD_UAV_RECONNAISSANCE.getCode());
        setBaseParam(paramVO);
        return cmdTaskService.sendCmd(paramVO);
    }



    private void setBaseParam(BaseCmdParam param) {
        ProcessDO process = processService.getProcess(param.getProcessId());
        DeductionCacheDTO currentDeduction = stageRoundService.getCurrentDeduction(param.getProcessId(), param.getDeductionType());
        param.setRoundId(currentDeduction.getCurrentRound().getRoundId());
        param.setStageId(currentDeduction.getCurrentRound().getCurrentStage().getStageId());
        if(ObjectUtil.isNotEmpty(param.getChessId())){
            if (StrUtil.isBlank(param.getTaskId())){
                param.setTaskId(param.getChessId().toString());
            }
            ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
            param.setCampCode(processChess.getCampCode());
        }
        param.setMapId(param.getDeductionType().equals(DeductionTypeEnum.ZS.getCode()) ? process.getZsMapId() : process.getZyMapId());
    }
}
