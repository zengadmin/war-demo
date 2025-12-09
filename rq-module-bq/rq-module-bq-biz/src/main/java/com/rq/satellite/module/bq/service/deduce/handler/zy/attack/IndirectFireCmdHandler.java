package com.rq.satellite.module.bq.service.deduce.handler.zy.attack;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.IndirectFireParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.DirectFireEffectDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.MoraleEffectUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


/**
 * 间瞄射击处理
 */
@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZY_CMD_INDIRECT_FIRE)
public class IndirectFireCmdHandler extends AbstractBusinessHandler<IndirectFireParamVO> {
    @Override
    public void executeCommand(IndirectFireParamVO param) {
        log.info("执行间瞄射击命令, 攻击方ID: {}, 目标ID: {}", param.getChessId(), param.getDefenderChessId());
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        ProcessChessDO defender = processChessService.getProcessChess(param.getDefenderChessId());
        if (attacker == null || defender == null) {
            log.error("执行命令失败: 攻击方或目标不存在 (攻击方ID: {}, 目标ID: {})", param.getChessId(), param.getDefenderChessId());
            return; // 命令执行失败，但不抛出异常，由上层处理
        }
        ChessEntityVO attackerProps = attacker.getData();
        ChessEntityVO targetProps = defender.getData();
        if (attackerProps == null || targetProps == null) {
            log.error("执行命令失败: 攻击方或目标属性获取失败 (攻击方ID: {}, 目标ID: {})", param.getChessId(), param.getDefenderChessId());
            return;
        }
        // 1. 计算攻击力
        double v = calculateEffectiveAttackPower(attackerProps);
        // 2. 投掷骰子 (1-10)
        int diceRoll = new Random().nextInt(10) + 1;
        String terrainCode = HexagonUtil.getHexagonByMap(attacker.getHexId(), param.getMapId()).getTerrainCode();
        // 居民地、崎岖地,陡崖
        if (TerrainEnum.ZY_JMD.getCode().equals(terrainCode) || TerrainEnum.ZY_QQD.getCode().equals(terrainCode) || TerrainEnum.ZY_DY.getCode().equals(terrainCode)) {
            diceRoll = -2;
            log.info("地形 '{}' 对骰子造成 -2 修正", terrainCode);
        }
        //敌方装甲等级
        String armorLevelStr = targetProps.getArmorLevel();
        int armorLevelNum = Integer.parseInt(armorLevelStr);
        if (armorLevelNum == 1 || armorLevelNum == 2) {
            diceRoll = -1;
            log.info("装甲等级 '{}' 对骰子造成 -1 修正", armorLevelStr);
        } else if (armorLevelNum == 3 || armorLevelNum == 4) {
            diceRoll = -2;
            log.info("装甲等级 '{}' 对骰子造成 -2 修正", armorLevelStr);
        }
        if (diceRoll < 0) {
            diceRoll = 1;
        }
        // 3. 根据攻击和骰子点数查询裁决表，获取基础伤害
        float baseDamageMultiplier = this.getDamageMultiplier((int) v, diceRoll);
        // 4. 计算最终伤害
        applyLoss(defender, baseDamageMultiplier);
        // 5. 返回结果
        param.setDefenderLossLevel(baseDamageMultiplier);
        param.setAttackerHexId(attacker.getHexId());
        param.setDefenderHexId(defender.getHexId());
    }

    /**
     * 更新棋子损失
     */
    private void applyLoss(ProcessChessDO chess, Float lossLevel) {
        if (lossLevel <= 0) return;
        ChessEntityVO props = chess.getData();
        Float currentLevel = props.getCurrentLevel();
        Float newLevel = currentLevel - lossLevel;
        if (newLevel <= 0) {
            // 棋子死亡
            chess.setDeathStatus(DeathStatusEnum.DEATH.getCode());
            props.setCurrentLevel(0F); // 确保当前等级为0
            log.info("棋子 {} 因损失 {} 级而死亡", chess.getChessName(), lossLevel);
        } else {
            // 棋子存活，更新等级
            props.setCurrentLevel(newLevel);
            log.info("棋子 {} 损失 {} 级，当前等级变为 {}", chess.getChessName(), lossLevel, newLevel);
        }
        // 更新
        processChessService.updateProcessChessData(chess);
    }

    /**
     * 计算攻击方有效攻击力
     */
    private double calculateEffectiveAttackPower(ChessEntityVO attackerProps) {
        // 1. 士气等级
        Integer moraleLevel = attackerProps.getMoraleLevel();
        // 2. 计算士气战斗力系数
        double moraleModifier = MoraleEffectUtil.getMoraleEffect(moraleLevel).combatValueMultiplier;
        return (double) attackerProps.getIndirectAttackForce() * attackerProps.getCurrentLevel() / attackerProps.getMaxLevel() * moraleModifier;
    }

    @Override
    public void commandResult(IndirectFireParamVO param) {
        // 1. 推送间瞄射击效果
        pushIndirectFireEffect(param);
        // 2. 推送战报
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        ProcessChessDO defenderChess = processChessService.getProcessChess(param.getDefenderChessId());
        String reportMsg = getReportMsg(param, attacker);
        super.addReport(param, attacker, reportMsg);
        processReportStatisticsService.addStatistics(param, attacker, defenderChess);
        // 3. 处理死亡棋子
        if (defenderChess.getDeathStatus().equals(DeathStatusEnum.DEATH.getCode())) {
            super.handlerChessDie(param, defenderChess);
        }
        // 4. 更新攻击方状态
        attacker.setStatus(ChessStatusEnums.ATTACK.getCode()); // 或其他合适的攻击后状态
        processChessService.updateProcessChessData(attacker);
    }

    @Override
    protected CommonResult cmdValidate(IndirectFireParamVO param) {
        // 1. 获取攻击方和目标
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        ProcessChessDO target = processChessService.getProcessChess(param.getDefenderChessId());
        if (attacker == null || target == null) {
            return CommonResult.error(1, "攻击方或目标不存在");
        }

        // 2. 同阵营不能攻击
        if (attacker.getCampCode().equals(target.getCampCode())) {
            return CommonResult.error(2, "不能攻击己方单位");
        }
        // 2. 验证攻击方攻击力
        ChessEntityVO chessProps = processChessService.getChessProps(attacker.getProcessId(), attacker.getId());
        Integer indirectAttackForce = chessProps.getIndirectAttackForce();
        if (indirectAttackForce <= 0) {
            return CommonResult.error(3, "攻击方无攻击力");
        }
        // 3. 验证攻击方攻击距离
        ProcessChessDO targetChess = processChessService.getProcessChess(param.getDefenderChessId());
        int distanceBetweenHexNums = HexagonUtil.distanceBetweenHexNums(attacker.getHexId(), targetChess.getHexId());
        if (distanceBetweenHexNums > chessProps.getIndirectShootRange()) {
            return CommonResult.error(4, "攻击距离超出范围");
        }
        // 4. 删除命令
        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(IndirectFireParamVO param) {
        // 添加命令到队列
        super.addCommand(param);
        return CommonResult.success();
    }


    // 间瞄攻击裁决表 (以攻击距离范围和骰子点数为索引)
    // 攻击力范围: [0-3], [4-6], [7-9], [10-12], [13-15], [16-18], [19+]
    private static final float[][] DETERMINATION_TABLE = {
            // 距离范围 [0-3] -> 索引 0
            {0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.5f, 0.5f},
            // 距离范围 [4-6] -> 索引 1
            {0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.5f, 1.0f, 1.0f, 1.0f},
            // 距离范围 [7-9] -> 索引 2
            {0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.5f, 1.0f, 1.0f, 1.0f, 1.0f},
            // 距离范围 [10-12] -> 索引 3
            {0.0f, 0.0f, 0.0f, 0.0f, 0.5f, 0.5f, 1.0f, 1.0f, 1.0f, 1.5f},
            // 距离范围 [13-15] -> 索引 4
            {0.0f, 0.0f, 0.0f, 0.5f, 0.5f, 1.0f, 1.0f, 1.0f, 1.5f, 1.5f},
            // 距离范围 [16-18] -> 索引 5
            {0.0f, 0.0f, 0.5f, 0.5f, 1.0f, 1.0f, 1.0f, 1.5f, 1.5f, 2.0f},
            // 距离范围 [19+] -> 索引 6
            {0.5f, 0.5f, 1.0f, 1.0f, 1.0f, 1.5f, 1.5f, 2.0f, 2.0f, 2.5f}};

    /**
     * 获取伤害倍数
     *
     * @param attackPower 攻击方攻击力
     * @param diceRoll    投掷的骰子点数 (1-10)
     * @return 伤害倍数
     */
    public float getDamageMultiplier(int attackPower, int diceRoll) {
        if (diceRoll < 1 || diceRoll > 10) {
            // 骰子点数异常，返回0伤害
            return 0.0f;
        }

        int rangeIndex = getRangeIndex(attackPower);
        // 裁决表中骰子点数从1开始，数组下标从0开始，所以减1
        return DETERMINATION_TABLE[rangeIndex][diceRoll - 1];
    }

    /**
     * 根据距离确定裁决表的范围索引
     *
     * @param distance 距离
     * @return 范围索引 (0-6)
     */
    private int getRangeIndex(int distance) {
        if (distance >= 0 && distance <= 3) return 0;
        if (distance <= 6) return 1;
        if (distance <= 9) return 2;
        if (distance <= 12) return 3;
        if (distance <= 15) return 4;
        if (distance <= 18) return 5;
        return 6; // 距离大于等于19
    }

    /**
     * 直瞄射击效果推送
     */
    private void pushIndirectFireEffect(IndirectFireParamVO param) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(param.getCampCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        DirectFireEffectDTO effectDTO = new DirectFireEffectDTO();
        effectDTO.setAttackerChessId(param.getChessId());
        effectDTO.setAttackerHexagon(param.getAttackerHexId());
        effectDTO.setDefenderChessId(param.getDefenderChessId()); // 目标棋子ID
        effectDTO.setDefenderHexagon(param.getDefenderHexId());
        effectDTO.setAttackType(param.getCmdCode());
        pushDTO.setPushData(effectDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.INDIRECT_FIRE.getCode()); //
        pushService.pushData(pushDTO);
    }

    /**
     * 生成战报消息
     */
    private String getReportMsg(IndirectFireParamVO param, ProcessChessDO attacker) {
        ProcessChessDO targetChess = processChessService.getProcessChess(param.getDefenderChessId());

        return String.format("%s对%s执行间瞄射击，%s损失%.1f级。", attacker.getChessName(), targetChess.getChessName(), targetChess.getChessName(), param.getDefenderLossLevel());
    }
}
