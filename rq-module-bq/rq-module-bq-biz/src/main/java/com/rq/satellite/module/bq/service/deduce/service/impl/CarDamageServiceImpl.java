package com.rq.satellite.module.bq.service.deduce.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import com.rq.satellite.module.bq.service.deduce.service.CarDamageService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 *
 */
@Service
@Slf4j
public class CarDamageServiceImpl implements CarDamageService {
    @Resource
    private ProcessChessService processChessService;

    /**
     * 计算车辆损伤修正后的最终修正值（用于后续裁决）
     *
     * @param processChessDO 棋子过程数据
     * @param mapId          地图ID
     * @return 车辆损伤修正结果（查表值）
     */
    @Override
    public Integer calculateCarDamage(ProcessChessDO processChessDO, Long mapId) {
        // 参数校验
        Integer baseValue = 0;
        if (processChessDO == null || mapId == null) {
            log.warn("车辆损伤计算参数异常: processChessDO={}, mapId={}, baseValue={}", processChessDO, mapId, baseValue);
            return baseValue;
        }

        ChessEntityVO chessProps = processChessService.getChessProps(processChessDO.getProcessId(), processChessDO.getId());
        if (chessProps == null) {
            log.warn("未获取到棋子属性: processId={}, chessId={}", processChessDO.getProcessId(), processChessDO.getId());
            return baseValue;
        }

        String type = chessProps.getType();
        if (!ChessSmallTypeEnums.MB.getCode().equals(type) && !ChessSmallTypeEnums.JB.getCode().equals(type) && !ChessSmallTypeEnums.PB.getCode().equals(type) && !ChessSmallTypeEnums.ZJ.getCode().equals(type)) {
            log.warn("车辆损伤修正-----不支持的车辆类型: {},棋子名称={}", type, processChessDO.getChessName());
            return baseValue;
        }
        try {
            int totalValue = baseValue;
            // === 状态修正：机动中 -2 ===
            String status = processChessDO.getStatus();
            if (ChessStatusEnums.MOVE.getCode().equals(status)) {
                totalValue -= 2;
            }

            // TODO === 堆叠修正（待实现）===
            boolean isStacked = checkStacked(processChessDO);
            if (isStacked) {
                totalValue += 2;
            }

            // 规则：若处于被压制状态，则 1
            Integer specialStatus = processChessDO.getSpecialStatus();
            if (ObjectUtil.isNotEmpty(specialStatus) && specialStatus.equals(1)) {
                totalValue += 1;
            }
            // === 士气修正 ===
            Integer moraleLevel = chessProps.getMoraleLevel();
            if (moraleLevel != null && moraleLevel < 0) {
                totalValue -= moraleLevel; // moraleLevel 为负，减负即加正
            }

            // === 投掷骰子（1~6）===
            int diceRoll = RandomUtil.randomInt(1, 7); // [1, 6]
            totalValue += diceRoll;

            // === 装甲级别查表 ===
            String armorLevel = chessProps.getArmorLevel();
            if (armorLevel == null || armorLevel.isEmpty()) {
                log.warn("装甲级别为空，使用默认轻型装甲，chessId={}", processChessDO.getId());
                armorLevel = "轻型装甲"; // 默认回退
            }

            return lookupDamageTable(totalValue, armorLevel);

        } catch (Exception e) {
            log.error("车辆损伤计算异常，返回原始值。processChessDO={}, mapId={}, baseValue={}", processChessDO, mapId, baseValue, e);
            return baseValue;
        }
    }

    /**
     * 查表获取车辆损伤修正结果
     */
    private int lookupDamageTable(int totalValue, String armorLevel) {
        // 标准化装甲级别名称
        String normalizedArmor = armorLevel;
        // 确定列索引
        int col;
        switch (normalizedArmor) {
            case "复合装甲":
                col = 0;
                break;
            case "重型装甲":
                col = 1;
                break;
            case "中型装甲":
                col = 2;
                break;
            case "轻型装甲":
                col = 3;
                break;
            default:
                log.warn("未知装甲类型: {}, 使用轻型装甲", armorLevel);
                col = 3;
        }

        // 表格数据：行 = 骰子总值区间，列 = 装甲类型
        int[][] table = {{-2, -2, -2, -1}, // ≤ -3
                {-2, -2, -1, 0},  // -2
                {-2, -2, -1, 0},  // -1
                {-2, -1, 0, 0},   // 0
                {-2, -1, 0, 0},   // 1
                {-2, 0, 0, 0},    // 2
                {-1, 0, 0, 0},    // 3
                {-1, 0, 0, 0},    // 4
                {-1, 0, 0, 0},    // 5
                {0, 0, 0, 0},     // 6
                {0, 0, 0, 0},     // 7
                {0, 0, 0, 0},     // 8
                {1, 1, 1, 1},     // 9
                {1, 1, 1, 2},     // 10
                {1, 2, 2, 2},     // 11
                {2, 2, 2, 2}      // ≥12
        };

        // 确定行索引
        int row;
        if (totalValue <= -3) {
            row = 0;
        } else if (totalValue >= 12) {
            row = 15;
        } else {
            row = totalValue + 3; // -2 → 1, -1 → 2, ..., 11 → 14
        }

        return table[row][col];
    }



    /**
     * 检查是否堆叠（同一 hex 内有多个己方单位）
     */
    private boolean checkStacked(ProcessChessDO currentChess) {
        ProcessChessSaveReqVO processChessSaveReqVO=new ProcessChessSaveReqVO();
        processChessSaveReqVO.setProcessId(currentChess.getProcessId());
        processChessSaveReqVO.setMapType(currentChess.getMapType());
        processChessSaveReqVO.setHexId(currentChess.getHexId());
        processChessSaveReqVO.setDeathStatus(DeathStatusEnum.ALIVE.getCode());
        List<ProcessChessDO> processChessList = processChessService.getProcessChessList(processChessSaveReqVO);
        int groupCount = 0; // 组级别计数
        int teamCount = 0;  // 班级别计数
        for(ProcessChessDO processChessDO : processChessList){
            ChessEntityVO chessProps = processChessService.getChessProps(processChessDO.getProcessId(), processChessDO.getId());
            String chessRank = chessProps.getChessRank();
            // 根据棋子等级进行分类统计
            if ("组".equals(chessRank)) {
                groupCount++;
            } else if ("班".equals(chessRank)) {
                teamCount++;
            }
        }
        // 判断是否超过堆叠限制
        // 两个组级别: groupCount > 2
        // 四个班级别: teamCount > 4
        // 一个组和两个班: groupCount >= 1 && teamCount > 2
        if (groupCount > 2 || teamCount > 4 || (groupCount >= 1 && teamCount > 2)) {
            return true;
        }
        return false;
    }
}
