package com.rq.satellite.module.bq.service.deduce.handler.zs.attack;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.LightWeaponParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_HEAVY_WEAPON_FIRE)
public class HeavyWeaponCmdHandler extends AbstractWeaponCmdHandler {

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
        if (attackerProps == null || attackerProps.getHeavyWeaponShootRange() == null) {
            return CommonResult.error(3, "攻击方重武器属性缺失");
        }

        // 4. 距离校验
        int distance = HexagonUtil.distanceBetweenHexNums(attacker.getHexId(), target.getHexId());
        if (distance > attackerProps.getHeavyWeaponShootRange()) {
            return CommonResult.error(4, "超出重武器射程");
        }

        // 5. 通视校验
        Boolean hasLineOfSight = lineOfSight(attacker.getHexId(), target.getHexId(), param);
        if (!hasLineOfSight) {
            return CommonResult.error(5, "目标遮挡");
        }
        // 6. 删除命令
        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    public Integer getBaseFirepower(ChessEntityVO attackerProps, int distance) {
        return firePowerService.getHeavyBaseFirepower(attackerProps, distance);
    }

    @Override
    public String getReportMsg(LightWeaponParamVO param, ProcessChessDO attacker, ProcessChessDO target) {
        String str = "";
        if( param.getLossLevel()==null || param.getLossLevel()==0){
            str = String.format("%s执行重武器攻击，攻击敌方棋子%s，敌方棋子损失0等级。",
                    attacker.getChessName(), target.getChessName());
        }
        else {
            str = String.format("%s执行重武器攻击，攻击敌方棋子%s，敌方棋子损失%d等级。",
                    attacker.getChessName(), target.getChessName(), param.getLossLevel());
        }
        if(null!=param.getFacilityDamage()&&param.getFacilityDamage()!=0){
            str = str + "造成设施泄露。";
        }
        return str;
    }
}

