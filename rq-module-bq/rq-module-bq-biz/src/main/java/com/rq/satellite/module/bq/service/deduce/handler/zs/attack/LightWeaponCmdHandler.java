package com.rq.satellite.module.bq.service.deduce.handler.zs.attack;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.LightWeaponParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_LIGHT_WEAPON_FIRE)
public class LightWeaponCmdHandler extends AbstractWeaponCmdHandler {

    @Override
    protected CommonResult cmdValidate(LightWeaponParamVO param) {
        // 1. 获取攻击方和目标
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        ProcessChessDO target = processChessService.getProcessChess(param.getTargetChessId());
        if (attacker == null || target == null) {
            return CommonResult.error(1, "攻击方或目标不存在");
        }
        // 2. 同阵营不能攻击
        if (attacker.getCampCode().equals(target.getCampCode())) {
            return CommonResult.error(2, "不能攻击己方单位");
        }
        // 3. 获取属性
        ChessEntityVO attackerProps = processChessService.getChessProps(attacker.getProcessId(), attacker.getId());
        if (attackerProps == null || attackerProps.getLightWeaponShootRange() == null) {
            return CommonResult.error(3, "攻击方轻武器属性缺失");
        }
        // 4. 距离校验
        int distance = HexagonUtil.distanceBetweenHexNums(attacker.getHexId(), target.getHexId());
        if (distance > attackerProps.getLightWeaponShootRange()) {
            return CommonResult.error(4, "超出轻武器射程");
        }
        // 5. 通视校验
        Boolean hasLineOfSight = lineOfSight(attacker.getHexId(), target.getHexId(), param);
        if (!hasLineOfSight) {
            return CommonResult.error(5, "目标遮挡");
        }
        ChessEntityVO targetProps = processChessService.getChessProps(attacker.getProcessId(), attacker.getId());
        // 被攻击对象类型校验  攻击对象一定是人员和车辆
        if (!ChessSmallTypeEnums.isCar(targetProps.getType()) && !ChessSmallTypeEnums.isPersonal(targetProps.getType())) {
            return CommonResult.error(5, "不支持的目标类型");
        }
        // 6. 删除命令
        super.deleteCommand(param);
        return CommonResult.success();
    }


    @Override
    public Integer getBaseFirepower(ChessEntityVO attackerProps, int distance) {
        return firePowerService.getLightBaseFirepower(attackerProps, distance);
    }

    @Override
    public String getReportMsg(LightWeaponParamVO param, ProcessChessDO attacker, ProcessChessDO target) {
        if (param.getLossLevel() == null || param.getLossLevel() == 0) {
            return String.format("%s执行轻武器攻击，攻击敌方棋子%s，敌方棋子损失0等级", attacker.getChessName(), target.getChessName());
        }
        return String.format("%s执行轻武器攻击，攻击敌方棋子%s，敌方棋子损失%d等级", attacker.getChessName(), target.getChessName(), param.getLossLevel());
    }
}

