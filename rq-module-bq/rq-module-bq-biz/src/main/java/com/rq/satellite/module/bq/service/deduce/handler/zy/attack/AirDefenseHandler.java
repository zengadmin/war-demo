package com.rq.satellite.module.bq.service.deduce.handler.zy.attack;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.AirDefenseParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.AssaultParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
//todo  被动指令是否需要加指令注解
@CmdHandlerType(CmdCodeEnums.ZY_CMD_AIR_DEFENSE)
public class AirDefenseHandler extends AbstractBusinessHandler<AirDefenseParamVO> {

    @Override
    public void executeCommand(AirDefenseParamVO param) {
        // 攻击棋子
        Long attackChessId = param.getChessId();
        if (attackChessId == null) {
            log.error("[防空]没有攻击棋子，{}", param);
            return;
        }

        ProcessChessDO attackChess = processChessService.getProcessChess(attackChessId);
        ChessEntityVO attackPropsData = attackChess.getData();
        String targetHexagon = param.getTargetHexagon();

        List<ProcessChessDO> enemyChess = getEnemyChess(param, attackChess, null);

        // 查询出防空棋子
        List<ProcessChessDO> enemyAirChess = new ArrayList<>();
        for (ProcessChessDO chess : enemyChess) {
            ChessEntityVO propsData = chess.getData();
            Integer airDefenseVal = propsData.getAirDefenseVal();
            if (airDefenseVal == null || airDefenseVal <= 0) {
                //无防空力
                continue;
            }
            Integer airDefenseRange = propsData.getAirDefenseRange();
            if (airDefenseRange == null || airDefenseRange <= 0) {
                // 无防空范围
                continue;
            }

            int distance = HexagonUtil.distanceBetweenHexNums(chess.getHexId(), targetHexagon);
            if (distance > airDefenseRange) {
                if (log.isDebugEnabled()) {
                    log.debug("{}[{}]在{}六角格，防空范围{}，距目标{}的距离为{}，不在防空范围内",
                            chess.getChessName(), chess.getId(), chess.getHexId(), airDefenseRange, targetHexagon, distance);
                }
                continue;
            }
            enemyAirChess.add(chess);
        }
        if (enemyAirChess.isEmpty()) {
            if (log.isDebugEnabled()) {
                log.debug("没有符合条件的防空棋子");
            }
            return;
        }
        // 计算防空力
        for (ProcessChessDO chess : enemyAirChess) {
            ChessEntityVO propsData = chess.getData();

            double combatCapabilityFactor = getCombatCapabilityFactor(propsData.getMoraleLevel());
            double airDefensePower = propsData.getAirDefenseVal() * propsData.getCurrentLevel() / propsData.getMaxLevel() * combatCapabilityFactor;
            // 随机数1-10
            int randomInt = RandomUtil.randomInt(1, 11);
            if (ChessSmallTypeEnums.HZJ.getCode().equals(attackChess.getChessType())) {
                randomInt = randomInt - 2;
            }
            int result = getDecisionResult(randomInt, airDefensePower);
            if (result == 0) {
                continue;
            }
            //攻击棋子等级- result
            Float currentLevel = attackPropsData.getCurrentLevel();
            if(result<0){
                result = 0;
            }
            currentLevel = currentLevel - result;
            if (currentLevel <= 0) {
                currentLevel = 0F;
                attackChess.setDeathStatus(DeathStatusEnum.DEATH.getCode());
            }
            attackPropsData.setId(attackChess.getId());
            attackPropsData.setCurrentLevel(currentLevel);
            processChessService.updateProcessChessData(attackChess);
            String reportResult = StrUtil.format("{}被防空棋子{}攻击，损失{}等级，当前等级{}",
                    attackChess.getChessName(), chess.getChessName(), result,currentLevel);
            super.addReport(param, attackChess, reportResult);
            if (currentLevel <= 0) {
                AssaultParamVO assaultParamVO = new AssaultParamVO();
                assaultParamVO.setProcessId(param.getProcessId())
                        .setDeductionType(param.getDeductionType())
                        // 实际没有指令，无需删除指令
                        .setTaskId("-1");
                handlerChessDie(assaultParamVO, attackChess);
                break;
            }
        }

    }

    /**
     * 根据骰子值和防空值，返回裁决表中的结果（0或1）
     * @param dice 骰子值（小于0自动按0处理，通常为非负整数）
     * @param aaValue 防空值（支持非负小数）
     * @return 0或1
     */
    public static int getDecisionResult(int dice, double aaValue) {
        // 1. 骰子值修正：小于0按0处理
        int adjustedDice = Math.max(dice, 0);

        // 2. 输入合法性校验：防空值不能为负数（合理数值范围）
        if (aaValue < 0) {
            throw new IllegalArgumentException("防空值不能为负数");
        }

        // 3. 核心裁决逻辑（适配小数防空值、修正后骰子值）
        switch (adjustedDice) {
            // 0为随机数小于0
            case 0:
            case 1:
            case 2:
            case 3:
                return 0;
            case 4:
                return aaValue >= 13.0 ? 1 : 0;
            case 5:
                return aaValue >= 11.0 ? 1 : 0;
            case 6:
                return aaValue >= 9.0 ? 1 : 0;
            case 7:
                return aaValue >= 7.0 ? 1 : 0;
            case 8:
                return aaValue >= 5.0 ? 1 : 0;
            case 9:
                return aaValue >= 3.0 ? 1 : 0;
            case 10:
                return 1;
            default:
                // 理论不会出现此值
                return 1;
        }
    }


    @Override
    public void commandResult(AirDefenseParamVO param) {

    }

    @Override
    protected CommonResult cmdValidate(AirDefenseParamVO param) {
        // 被动指令
        return CommonResult.error(CmdCodeEnums.ZY_CMD_AIR_DEFENSE.getOrder(), "无法主动下防空指令");
    }

    @Override
    protected CommonResult sendCmd(AirDefenseParamVO param) {
        return CommonResult.success();
    }


}
