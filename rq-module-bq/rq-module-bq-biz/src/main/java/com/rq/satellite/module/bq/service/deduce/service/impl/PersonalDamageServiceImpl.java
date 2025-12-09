package com.rq.satellite.module.bq.service.deduce.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import com.rq.satellite.module.bq.enums.TerrainEnum;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.PersonalDamageService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 个人战损处理
 */
@Service
@Slf4j
public class PersonalDamageServiceImpl implements PersonalDamageService {
    @Resource
    private ProcessChessService processChessService;

    /**
     * 计算人员损失修正后的结果
     *
     * @param processChessDO 棋子过程数据
     * @param mapId          地图ID
     * @return 修正后的最终结果（-2, -1, 0, 1, 2）
     */
    @Override
    public Integer calculatePersonalDamage(ProcessChessDO processChessDO, Long mapId) {
        // 参数校验
        Integer baseValue=0;
        if (processChessDO == null || mapId == null ) {
            log.error("人员损失处理参数异常: processChessDO={}, mapId={}, baseValue={}", processChessDO, mapId, baseValue);
            return baseValue;
        }
        ChessEntityVO chessProps = processChessService.getChessProps(processChessDO.getProcessId(), processChessDO.getId());
        if (chessProps == null) {
            log.error("未获取到棋子属性: processId={}, chessId={}", processChessDO.getProcessId(), processChessDO.getId());
            return baseValue;
        }

        String type = chessProps.getType();
        if (!ChessSmallTypeEnums.BB.getCode().equals(type)) {
            log.error("人员损失---不支持的人员类型: {},棋子名称={}", type, processChessDO.getChessName());
            return baseValue;
        }

        try {
            String hexId = processChessDO.getHexId();
            if (hexId == null) {
                log.error("棋子位置 hexId 为空，无法计算人员损失，processId={}", processChessDO.getId());
                return baseValue;
            }

            Hexagon hexagon = HexagonUtil.getHexagonByMap(hexId, mapId);
            if (hexagon == null) {
                log.error("未找到对应六边形地形数据，hexId={}, mapId={}", hexId, mapId);
                return baseValue;
            }

            int totalValue = baseValue;

            // 状态修正
            String status = processChessDO.getStatus();
            if (ChessStatusEnums.HIDE.getCode().equals(status)) {
                totalValue -= 1;
            } else if (ChessStatusEnums.MOVE.getCode().equals(status)) {
                totalValue -= 2;
            }

            // 堆叠修正
            if (checkStacked(processChessDO)) {
                totalValue += 2;
            }

            // 压制修正
            Integer specialStatus = processChessDO.getSpecialStatus();
            if (ObjectUtil.isNotEmpty(specialStatus) && specialStatus.equals(1)) {
                totalValue += 2;
            }

            // 地形修正
            String terrainCode = hexagon.getTerrainCode();
            if (TerrainEnum.ZS_JGSN.getCode().equals(terrainCode)) {
                totalValue -= 5;
            } else if (
                    TerrainEnum.ZS_PTSN.getCode().equals(terrainCode)
                    ||TerrainEnum.ZS_PTSN_CCSS.getCode().equals(terrainCode)
                    ||TerrainEnum.ZS_PTSN_SCSS.getCode().equals(terrainCode)
            ) {
                totalValue -= 3;
            }

            // 士气修正
            Integer moraleLevel = chessProps.getMoraleLevel();
            if (moraleLevel != null && moraleLevel < 0) {
                totalValue -= moraleLevel; // moraleLevel 为负，减负即加正
            }

            // 投掷骰子（1~6）
            int diceRoll = RandomUtil.randomInt(1, 7);
            totalValue += diceRoll;

            // 根据总值查表修正
            return getPersonnelLossCorrection(totalValue);

        } catch (Exception e) {
            log.error("人员损失处理异常: processChessDO={}, mapId={}, baseValue={}", processChessDO, mapId, baseValue, e);
            return baseValue; // 异常时返回原始值，避免中断流程
        }
    }

    /**
     * 根据总骰子值返回人员损失修正结果
     *
     * @param totalValue 总修正值（含状态、地形、士气、骰子等）
     * @return 修正结果：-2, -1, 0, 1, 2
     */
    private int getPersonnelLossCorrection(int totalValue) {
        if (totalValue < 0) {
            return -2;
        } else if (totalValue <= 3) { // 1~3
            return -1;
        } else if (totalValue <= 5) { // 4~5
            return 0;
        } else if (totalValue <= 7) { // 6~7
            return 1;
        } else { // 8+
            return 2;
        }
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
