package com.rq.satellite.module.bq.service.deduce.handler.zs.attack;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.LightWeaponParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.CampEnum;
import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.WebsocketCodeEnum;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.AttackEffectDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.FirePowerService;
import com.rq.satellite.module.bq.service.deduce.service.WeaponService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public abstract class AbstractWeaponCmdHandler extends AbstractBusinessHandler<LightWeaponParamVO> {

    @Resource
    private WeaponService weaponService;
    @Resource
    public FirePowerService firePowerService;

    @Override
    public void executeCommand(LightWeaponParamVO param) {
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        ProcessChessDO target = processChessService.getProcessChess(param.getTargetChessId());
        ChessEntityVO attackerProps = processChessService.getChessProps(attacker.getProcessId(), attacker.getId());
        // 1. 获取射距
        int distance = HexagonUtil.distanceBetweenHexNums(attacker.getHexId(), target.getHexId());
        // 2. 查基础火力值
        Integer baseFirepower = getBaseFirepower(attackerProps, distance);
        weaponService.executeWeaponCmd(param, baseFirepower);
    }


    @Override
    public void commandResult(LightWeaponParamVO param) {
        //推送攻击效果
        pushAttackEffect(param);
        // 死亡处理
        ProcessChessDO target = processChessService.getProcessChess(param.getTargetChessId());
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        // 战报推送
        String reportMsg = getReportMsg(param, attacker, target);
        // 添加推演统计
        processReportStatisticsService.addStatistics(param, target);
        super.addReport(param, attacker, reportMsg);
        if (target.getDeathStatus() == 1) {
            handlerChessDie(param, target);
        }

        attacker.setStatus(ChessStatusEnums.ATTACK.getCode());
        processChessService.updateProcessChessData(attacker);
    }

    @Override
    protected CommonResult sendCmd(LightWeaponParamVO param) {
        super.addCommand(param);
        return CommonResult.success();
    }

    private void pushAttackEffect(LightWeaponParamVO param) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(param.getCampCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        AttackEffectDTO attackEffectDTO = new AttackEffectDTO();
        attackEffectDTO.setChessId(param.getChessId());
        attackEffectDTO.setTargetChessId(param.getTargetChessId());
        attackEffectDTO.setAttackType(param.getCmdCode());
        attackEffectDTO.setChessHexId(param.getChessHexId());
        attackEffectDTO.setTargetHexId(param.getTargetHexId());
        pushDTO.setPushData(attackEffectDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.WEAPON_ATTACK.getCode());
        pushService.pushData(pushDTO);
    }


    public abstract Integer getBaseFirepower(ChessEntityVO attackerProps, int distance);

    public abstract String getReportMsg(LightWeaponParamVO param,ProcessChessDO attacker,ProcessChessDO target);

}

