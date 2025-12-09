package com.rq.satellite.module.bq.service.deduce.handler.zy.attack;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.AirDefenseParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.BombingParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.dto.BombingDTO;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.BombingEffectDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 轰炸打击指令
 */
@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZY_CMD_BOMBING)
public class BombingCmdHandler extends AbstractBusinessHandler<BombingParamVO> {
    @Resource
    private StageRoundService stageRoundService;
    @Resource
    private AirDefenseHandler airDefenseHandler;

    @Override
    public void executeCommand(BombingParamVO param) {

        AirDefenseParamVO airDefenseParamVO = BeanUtils.toBean(param, AirDefenseParamVO.class);
        airDefenseParamVO.setTargetHexagon(param.getTargetHexagon());
        airDefenseHandler.executeCommand(airDefenseParamVO);
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        // 棋子是否死亡
        if (DeathStatusEnum.DEATH.getCode().equals(attacker.getDeathStatus())) {
            return;
        }

        ChessEntityVO attackProps =attacker.getData();
        Integer attackPower = attackProps.getAttackPower();
        // 2. 投掷骰子 (1-10)
        int diceRoll = new Random().nextInt(10) + 1;
        String terrainCode = HexagonUtil.getHexagonByMap(param.getTargetHexagon(), param.getMapId()).getTerrainCode();
        // 居民地、崎岖地,陡崖
        if (TerrainEnum.ZY_JMD.getCode().equals(terrainCode) || TerrainEnum.ZY_QQD.getCode().equals(terrainCode) || TerrainEnum.ZY_DY.getCode().equals(terrainCode)) {
            diceRoll = -2;
            log.info("地形 '{}' 对骰子造成 -2 修正", terrainCode);
        }
        //装甲等级
        String armorLevelStr = attackProps.getArmorLevel();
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
        // 裁决损失结果
        float damageMultiplier = this.getDamageMultiplier(attackPower, diceRoll);
        List<ProcessChessDO> enemyChess = super.getEnemyChess(param, attacker, param.getTargetHexagon());
        List<ProcessChessDO> processChessDieList = new ArrayList<>();
        List<BombingDTO> bombingDTOList = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(enemyChess)) {
            for (ProcessChessDO enemy : enemyChess) {
                // 更新棋子受损等级
                applyLoss(enemy, damageMultiplier, processChessDieList, bombingDTOList);
            }
        }
        // 记录死亡棋子
        param.setProcessChessDieList(processChessDieList);
        // 记录受损棋子
        param.setBombingDTOList(bombingDTOList);
        //记录受打击棋子
        param.setTargetChess(enemyChess);
    }

    /**
     * 更新棋子损失等级
     */
    private void applyLoss(ProcessChessDO chess, Float lossLevel, List<ProcessChessDO> processChessDieList, List<BombingDTO> bombingDTOList) {
        if (lossLevel <= 0) return;
        ChessEntityVO props = chess.getData();
        Float currentLevel = props.getCurrentLevel();
        Float newLevel = currentLevel - lossLevel;
        if (newLevel <= 0) {
            // 棋子死亡
            chess.setDeathStatus(DeathStatusEnum.DEATH.getCode());
            props.setCurrentLevel(0F); // 确保当前等级为0
            processChessDieList.add(chess);
            log.info("棋子 {} 因损失 {} 级而死亡", chess.getChessName(), lossLevel);
        } else {
            // 棋子存活，更新等级
            props.setCurrentLevel(newLevel);
            bombingDTOList.add(new BombingDTO(chess.getId(), chess.getChessName(), lossLevel));
            log.info("棋子 {} 损失 {} 级，当前等级变为 {}", chess.getChessName(), lossLevel, newLevel);
        }
        // 更新
        processChessService.updateProcessChessData(chess);
    }

    @Override
    public void commandResult(BombingParamVO param) {
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        // 1. 推送远程攻击效果
        pushLongRangeEffect(param, attacker);
        // 2. 推送战报
        String reportMsg = getReportMsg(param, attacker);
        super.addReport(param, attacker, reportMsg);
        processReportStatisticsService.addStatistics(param);
        // 3. 处理死亡棋子
        List<ProcessChessDO> processChessDieList = param.getProcessChessDieList();
        if (ObjectUtil.isNotEmpty(processChessDieList)) {
            for (ProcessChessDO chess : processChessDieList) {
                super.handlerChessDie(param, chess);
            }
        }
        // 4. 更新攻击方状态
        attacker.setStatus(ChessStatusEnums.ATTACK.getCode()); // 或其他合适的攻击后状态
        RoundCacheDTO currentRound = stageRoundService.getCurrentRound(param.getProcessId(), param.getDeductionType());
        attacker.setBombingRoundNumber(currentRound.getRoundNumber());
        processChessService.updateProcessChessData(attacker);
    }

    @Override
    protected CommonResult cmdValidate(BombingParamVO param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        if (processChess == null) {
            return CommonResult.error(1, "攻击方不存在");
        }
        if (ObjectUtil.isEmpty(param.getTargetHexagon())) {
            return CommonResult.error(2, "轰炸打击六角格为空");
        }
        // 上回合数
        Integer lastRoundNumber = processChess.getBombingRoundNumber();
        if (ObjectUtil.isNotEmpty(lastRoundNumber)) {
            RoundCacheDTO currentRound = stageRoundService.getCurrentRound(param.getProcessId(), param.getDeductionType());
            Integer currentRoundNumber = currentRound.getRoundNumber();
            if (currentRoundNumber - lastRoundNumber < 2) {
                return CommonResult.error(3, "轰炸需要间隔两回合");
            }
        }
        ChessEntityVO propsData = processChess.getData();
        Integer attackPower = propsData.getAttackPower();
        if (attackPower == null) {
            return CommonResult.error(4, "无轰炸攻击力");
        }
        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(BombingParamVO param) {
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
     * 轰炸效果推送
     */
    private void pushLongRangeEffect(BombingParamVO param, ProcessChessDO attacker) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(param.getCampCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        BombingEffectDTO effectDTO = new BombingEffectDTO();
        effectDTO.setAttackerChessId(param.getChessId());
        effectDTO.setAttackerHexagon(attacker.getHexId());
        effectDTO.setDefenderHexagon(param.getTargetHexagon());
        effectDTO.setAttackType(param.getCmdCode());
        pushDTO.setPushData(effectDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.BOMBING_ATTACK.getCode());
        pushService.pushData(pushDTO);
    }

    /**
     * @param param    轰炸参数对象
     * @param attacker 攻击方棋子
     * @return 战报信息
     */
    private String getReportMsg(BombingParamVO param, ProcessChessDO attacker) {
        List<BombingDTO> damagedTargets = param.getBombingDTOList(); // 受损目标
        List<ProcessChessDO> destroyedTargets = param.getProcessChessDieList();           // 被摧毁目标

        StringBuilder report = new StringBuilder();
        report.append(String.format("%s执行轰炸打击。", attacker.getChessName()));

        // 添加受损单位信息
        if (ObjectUtil.isNotEmpty(damagedTargets)) {
            report.append("受损单位：");
            for (int i = 0; i < damagedTargets.size(); i++) {
                BombingDTO target = damagedTargets.get(i);
                // 直接显示损失等级数值，保留两位小数
                report.append(String.format("%s(损失%.1f)", target.getChessName(), target.getLossLevel()));
                if (i < damagedTargets.size() - 1) report.append(", ");
            }
            report.append("；");
        }

        // 添加被摧毁单位信息
        if (ObjectUtil.isNotEmpty(destroyedTargets)) {
            report.append("摧毁单位：");
            for (int i = 0; i < destroyedTargets.size(); i++) {
                ProcessChessDO target = destroyedTargets.get(i);
                report.append(target.getChessName()); // 假设ProcessChessDO也有getChessName()
                if (i < destroyedTargets.size() - 1) report.append(", ");
            }
            report.append("；");
        }

        // 如果没有目标被影响，说明可能攻击落空或无有效目标
        if ((damagedTargets == null || damagedTargets.isEmpty()) && (destroyedTargets == null || destroyedTargets.isEmpty())) {
            if(ObjectUtil.isEmpty(param.getTargetChess())) {
                report.append("无有效目标；");
            }else {
                report.append("未造成敌方单位损失；");
            }
        }

        // 移除末尾多余的分号和空格
        String finalReport = report.toString().trim();
        if (finalReport.endsWith("；")) {
            finalReport = finalReport.substring(0, finalReport.length() - 1);
        }

        return finalReport;
    }
}
