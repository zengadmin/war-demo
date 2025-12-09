package com.rq.satellite.module.bq.service.deduce.handler.zy.attack;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.DirectFireParamVO;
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

import java.util.*;

/**
 * 直瞄射击处理
 */
@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZY_CMD_DIRECT_FIRE)
public class DirectFireCmdHandler extends AbstractBusinessHandler<DirectFireParamVO> {


    @Override
    public void executeCommand(DirectFireParamVO param) {
        try {

            // 1. 获取攻击方和防御方棋子
            ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
            if (attacker == null) {
                log.warn("攻击方棋子不存在，chessId: {}", param.getChessId());
                return;
            }
            ChessEntityVO attackerProps = attacker.getData();
            if (attackerProps == null) {
                log.error("攻击方棋子属性为空，chessId: {}", param.getChessId());
                return;
            }
            // 获取目标格上的敌方单位
            ProcessChessDO defender = processChessService.getProcessChess(param.getDefenderChessId());
            ChessEntityVO defenderProps =defender.getData();;
            if (defenderProps == null) {
                log.error("防御方棋子属性为空，chessId: {}", defender.getId());
                return;
            }
            // 3. 计算攻防比
            double attackPower = calculateEffectiveAttackPower(attackerProps, defenderProps, attacker, param.getMapId());
            double defensePower = calculateEffectiveDefensePower(defenderProps, defender, param.getMapId());
            double ratio = attackPower / defensePower;
            log.info("攻击方: {}, 防御方: {}, 攻击力: {}, 防御力: {}, 攻防比: {}", attacker.getChessName(), defender.getChessName(), attackPower, defensePower, ratio);
            // 4. 调整攻防比到表格范围 (0.33 - 8)
            String tableColumn = getTableColumn(ratio);
            // 5. 掷骰子 (1-10)
            int dice = new Random().nextInt(10) + 1;
            log.info("直瞄射击掷骰子结果: {}", dice);
            // 6. 查找裁决表
            String[] row = DIRECT_FIRE_TABLE[dice - 1];
            String resultStr = row[getColumnIndex(tableColumn)];
            log.info("查表结果 (骰子: {}, 列: {}): {}", dice, tableColumn, resultStr);
            // 7. 解析裁决结果 (A/D)
            String[] parts = resultStr.split("/");
            Float attackerLossLevel = Float.parseFloat(parts[0]);
            Float defenderLossLevel = Float.parseFloat(parts[1]);
            log.info("裁决结果 - 攻方损失: {}级, 防方损失: {}级", attackerLossLevel, defenderLossLevel);
            // 处理防御方损失
            if (defenderLossLevel > 0) {
                applyLoss(defender, defenderLossLevel);
            }
            // 处理攻击方损失
            if (attackerLossLevel > 0) {
                applyLoss(defender,attackerLossLevel);
            }
            // 保存参数以便后续使用
            param.setAttackerLossLevel(attackerLossLevel);
            param.setDefenderLossLevel(defenderLossLevel);
            param.setAttackerHexId(attacker.getHexId());
            param.setDefenderHexId(defender.getHexId());
        } catch (Exception e) {
            log.error("直瞄射击裁决执行异常", e);
        }
    }

    @Override
    public void commandResult(DirectFireParamVO param) {
        // 1. 推送直瞄射击效果
        pushDirectFireEffect(param);
        // 2. 推送战报
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        ProcessChessDO defenderChess = processChessService.getProcessChess(param.getDefenderChessId());
        String reportMsg = getReportMsg(param, attacker);
        super.addReport(param, attacker, reportMsg);
        processReportStatisticsService.addStatistics(param,attacker,defenderChess);
        // 3. 处理死亡棋子
        if (attacker.getDeathStatus().equals(DeathStatusEnum.DEATH.getCode())) {
            super.handlerChessDie(param, attacker);
        }
        if (defenderChess.getDeathStatus().equals(DeathStatusEnum.DEATH.getCode())) {
            super.handlerChessDie(param, defenderChess);
        }
        // 4. 更新攻击方状态
        attacker.setStatus(ChessStatusEnums.ATTACK.getCode()); // 或其他合适的攻击后状态
        processChessService.updateProcessChessData(attacker);
    }

    @Override
    protected CommonResult cmdValidate(DirectFireParamVO param) {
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
        Integer directAttackForce = chessProps.getDirectAttackForce();
        if (directAttackForce <= 0) {
            return CommonResult.error(2, "攻击方无攻击力");
        }
        if (chessProps.getDirectAttackRange() == null){
            return CommonResult.error(4, "攻击方无攻击距离");
        }
        // 3. 验证攻击方攻击距离
        ProcessChessDO targetChess = processChessService.getProcessChess(param.getDefenderChessId());
        int distanceBetweenHexNums = HexagonUtil.distanceBetweenHexNums(attacker.getHexId(), targetChess.getHexId());
        if (distanceBetweenHexNums > chessProps.getDirectAttackRange()) {
            return CommonResult.error(3, "攻击距离超出范围");
        }
        // 4. 删除命令
        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(DirectFireParamVO param) {
        // 添加命令到队列
        super.addCommand(param);
        return CommonResult.success();
    }

    /**
     * 计算攻击方有效攻击力
     */
    private double calculateEffectiveAttackPower(ChessEntityVO attackerProps, ChessEntityVO defenderProps, ProcessChessDO attacker, Long mapId) {
        // 1. 士气等级
        Integer moraleLevel = attackerProps.getMoraleLevel();
        // 2. 计算士气战斗力系数
        double moraleModifier = MoraleEffectUtil.getMoraleEffect(moraleLevel).combatValueMultiplier;
        // 3 攻击方装甲等级
        String attackArmorLevel = attackerProps.getArmorLevel();
        // 4 防御方装甲等级
        String defenderArmorLevel = defenderProps.getArmorLevel();
        // 5 攻击差
        int armorLevel = Integer.parseInt(attackArmorLevel) - Integer.parseInt(defenderArmorLevel);
        return (double) attackerProps.getDirectAttackForce() * attackerProps.getCurrentLevel() / attackerProps.getMaxLevel() * moraleModifier * (1 + armorLevel * 0.1);
    }

    /**
     * 计算防御方有效防御力
     */
    private double calculateEffectiveDefensePower(ChessEntityVO defenderProps, ProcessChessDO defender, Long mapId) {
        // 1. 士气等级
        Integer moraleLevel = defenderProps.getMoraleLevel();
        // 2. 计算士气战斗力系数
        double moraleModifier = MoraleEffectUtil.getMoraleEffect(moraleLevel).combatValueMultiplier;
        // 3. 获取地形修正值
        int terrainValue = HexagonUtil.getHexagonByMap(defender.getHexId(), mapId).getTerrainCode().equals(TerrainEnum.ZY_QQD.getCode()) ? 1 : 0;

        return (double) defenderProps.getDirectAttackForce() * defenderProps.getCurrentLevel() / defenderProps.getMaxLevel() * moraleModifier * (1 + terrainValue * 0.1);

    }

    /**
     * 根据攻防比获取表格列索引
     */
    private String getTableColumn(double ratio) {
        if (ratio <= 0.33) { // 1/3
            return "1/3";
        } else if (ratio <= 0.5) { // 1/2
            return "1/2";
        } else if (ratio <= 0.75) { // 3/4
            return "3/4";
        } else if (ratio <= 1.0) { // 1/1
            return "1/1";
        } else if (ratio <= 1.5) { // 3/2
            return "3/2";
        } else if (ratio <= 2.0) { // 2/1
            return "2/1";
        } else if (ratio <= 2.5) { // 5/2
            return "5/2";
        } else if (ratio <= 3.0) { // 3/1
            return "3/1";
        } else if (ratio <= 4.0) { // 4/1
            return "4/1";
        } else if (ratio <= 5.0) { // 5/1
            return "5/1";
        } else if (ratio <= 6.0) { // 6/1
            return "6/1";
        } else if (ratio <= 8.0) { // 8/1
            return "8/1";
        } else {
            return "8/1"; // 大于8按8/1列处理
        }
    }

    private int getColumnIndex(String columnKey) {
        switch (columnKey) {
            case "1/3":
                return 0;
            case "1/2":
                return 1;
            case "3/4":
                return 2;
            case "1/1":
                return 3;
            case "3/2":
                return 4;
            case "2/1":
                return 5;
            case "5/2":
                return 6;
            case "3/1":
                return 7;
            case "4/1":
                return 8;
            case "5/1":
                return 9;
            case "6/1":
                return 10;
            case "8/1":
                return 10; // 对应最后一列
            default:
                return -1; // Should not happen if getTableColumn is correct
        }
    }


    /**
     * 应用损失到棋子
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
        // 更新数据库
        processChessService.updateProcessChessData(chess);
    }

    /**
     * 直瞄射击效果推送
     */
    private void pushDirectFireEffect(DirectFireParamVO param) {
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
        // 8. 更新棋子状态
        pushDTO.setPushData(effectDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.DIRECT_FIRE.getCode()); //
        pushService.pushData(pushDTO);
    }

    /**
     * 生成战报消息
     */
    private String getReportMsg(DirectFireParamVO param, ProcessChessDO attacker) {
        ProcessChessDO targetChess = processChessService.getProcessChess(param.getDefenderChessId());

        return String.format("%s对%s执行直瞄射击，%s损失%.1f级，%s损失%.1f级。",
                attacker.getChessName(),
                targetChess.getChessName(),
                attacker.getChessName(),
                param.getAttackerLossLevel(),
                targetChess.getChessName(),
                param.getDefenderLossLevel());
    }

    // --- 直瞄射击裁决表 ---
    // 0: 1/3, 1: 1/2, 2: 3/4, 3: 1/1, 4: 3/2, 5: 2/1, 6: 5/2, 7: 3/1, 8: 4/1, 9: 5/1, 10: 8/1
    private static final String[][] DIRECT_FIRE_TABLE = {
            // Row for Dice = 1
            {"2/0", "1/0", "0.5/0", "0.5/0", "0.5/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1"},
            // Row for Dice = 2
            {"2/0", "1/0", "0.5/0", "0.5/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1"},
            // Row for Dice = 3
            {"1/0", "0.5/0", "0.5/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1"},
            // Row for Dice = 4
            {"1/0", "0.5/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1"},
            // Row for Dice = 5
            {"0.5/0", "0.5/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1", "0/1"},
            // Row for Dice = 6
            {"0.5/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1", "0/1", "0/1"},
            // Row for Dice = 7
            {"0.5/0", "0/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1", "0/1", "0/1", "0/1.5"},
            // Row for Dice = 8
            {"0/0", "0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1", "0/1", "0/1", "0/1", "0/1.5"},
            // Row for Dice = 9
            {"0/0", "0/0", "0/0", "0/0", "0/0.5", "0/1", "0/1", "0/1", "0/1", "0/1.5", "0/2"},
            // Row for Dice = 10
            {"0/0", "0/0", "0/0", "0/0.5", "0/1", "0/1", "0/1", "0/1.5", "0/1.5", "0/2", "0/3"}};
}
