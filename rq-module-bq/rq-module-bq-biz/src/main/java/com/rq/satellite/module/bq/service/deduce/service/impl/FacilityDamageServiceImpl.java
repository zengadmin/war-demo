package com.rq.satellite.module.bq.service.deduce.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.engine.cache.service.DeductionCacheService;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.service.FacilityDamageService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.process.ProcessService;
import com.rq.satellite.module.bq.service.processfsfile.ProcessFsFileService;
import com.rq.satellite.module.bq.service.scenario.ScenarioFsFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 设施损毁逻辑
 */
@Service
@Slf4j
public class FacilityDamageServiceImpl implements FacilityDamageService {
    @Resource
    private ProcessChessService processChessService;
    @Resource
    private DeductionCacheService deductionCacheService;
    @Resource
    private ProcessService processService;
    @Resource
    private ProcessFsFileService processFsFileService;

    // 泄露等级映射
    private static final int INVALID = 0; // 无效
    private static final int LIGHT = 1;   // 轻
    private static final int MEDIUM = 2;  // 中

    /**
     * 计算设施损毁
     *
     * @param processChessDO 棋子信息
     * @param cmdCode        命令码
     * @param isDirectHit    是否命中
     * @return 0~10，0为无效
     */
    @Override
    public Integer calculateFacilityDamage(ProcessChessDO processChessDO, Hexagon hexagon, String cmdCode, Boolean isDirectHit) {
        if (processChessDO == null || cmdCode == null) {
            log.warn("设施损毁计算参数为空: processChessDO={}, cmdCode={}", processChessDO, cmdCode);
            return INVALID;
        }

        ChessEntityVO chessProps = processChessService.getChessProps(processChessDO.getProcessId(), processChessDO.getId());
        if (chessProps == null) {
            log.warn("未获取到棋子属性: processId={}, chessId={}", processChessDO.getProcessId(), processChessDO.getId());
            return INVALID;
        }

        // 投骰子（1~10）
        int dice = RandomUtil.randomInt(1, 11); // [1,10]
        int finalDice = dice;

        // 炮击口径修正
        if (CmdCodeEnums.ZS_CMD_ARTILLERY.getCode().equals(cmdCode)) {
            String caliber = chessProps.getArtilleryCaliber();
            if ("轻型".equals(caliber)) {
                finalDice -= 1;
            } else if ("重型".equals(caliber)) {
                finalDice += 2;
            }
            // clamp to [1,10]
            finalDice = Math.max(1, Math.min(10, finalDice));
        }

        // 根据设施类型 + 命令类型查表
        int result = INVALID;
        try {
            if (hexagon.getTerrainCode().indexOf(ChessSmallTypeEnums.CCSS.getCode())>=0) {
                // 存储设施
                result = lookupCCSS(cmdCode, finalDice, isDirectHit);
            } else if (hexagon.getTerrainCode().indexOf(ChessSmallTypeEnums.SCSS.getCode())>=0) {
                // 生产设施
                result = lookupSCSS(cmdCode, finalDice, isDirectHit);
            }
        } catch (Exception e) {
            log.error("设施损毁裁决异常", e);
            return INVALID;
        }

        if (INVALID != result) {
            ProcessDO processDO = processService.getProcess(processChessDO.getProcessId());
            if (processDO.getFacilityLossStartRound() == null) {
                DeductionCacheDTO deduction = deductionCacheService.getDeduction(processChessDO.getProcessId(), DeductionTypeEnum.ZS.getCode());
                processDO.setFacilityLossLevel(result);
                processDO.setFacilityLossStartRound(deduction.getCurrentRound().getRoundNumber());
                processDO.setFacilityLossHexId(hexagon.getId());
                processService.update(processDO);
                processChessService.updateAllChessMoraleLevel(processChessDO.getProcessId(),-1);
                processFsFileService.updateFsData(processDO.getId(),hexagon.getId(),processDO.getZyEquipmentPoint());
            }
        }

        log.info("设施损毁裁决完成: cmdCode={}, rawDice={}, finalDice={}, damageLevel={}", cmdCode, dice, finalDice, result);
        return result;
    }

    // 存储设施裁决表
    private int lookupCCSS(String cmdCode, int dice, Boolean isDirectHit) {
        // 骰子索引 1~10 → 数组下标 0~9
        if (CmdCodeEnums.ZS_CMD_HEAVY_WEAPON_FIRE.getCode().equals(cmdCode)) {
            // 重武器直击
            int[] table = {INVALID, INVALID, INVALID, INVALID, LIGHT, LIGHT, LIGHT, LIGHT, LIGHT, MEDIUM};
            return table[dice - 1];
        } else if (CmdCodeEnums.ZS_CMD_ARTILLERY.getCode().equals(cmdCode)) {
            // 根据表格，“炮击”列实际使用的是“命中”列（第3列），第4列为空或更弱，故忽略
            int[] tableHit = {INVALID, INVALID, LIGHT, LIGHT, LIGHT, LIGHT, LIGHT, LIGHT, MEDIUM, MEDIUM};
            int[] tableUnHit = {INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, LIGHT, LIGHT, MEDIUM, MEDIUM};
            if (isDirectHit) {
                return tableHit[dice - 1];
            } else {
                return tableUnHit[dice - 1];
            }
        } else {
            // 突击对存储设施无效
            return INVALID;
        }
    }

    // 生产设施裁决表
    private int lookupSCSS(String cmdCode, int dice, Boolean isDirectHit) {
        if (CmdCodeEnums.ZS_CMD_ASSAULT.getCode().equals(cmdCode)) {
            // 突击
            int[] table = {INVALID, INVALID, INVALID, INVALID, INVALID, LIGHT, LIGHT, LIGHT, LIGHT, LIGHT};
            return table[dice - 1];
        } else if (CmdCodeEnums.ZS_CMD_HEAVY_WEAPON_FIRE.getCode().equals(cmdCode)) {
            // 重武器直击
            int[] table = {INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, LIGHT, LIGHT, LIGHT};
            return table[dice - 1];
        } else if (CmdCodeEnums.ZS_CMD_ARTILLERY.getCode().equals(cmdCode)) {
            // 炮击（命中列）
            int[] tableHit = {INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, LIGHT, LIGHT};
            int[] tableUnHit = {INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, INVALID, MEDIUM};
            if (isDirectHit) {
                return tableHit[dice - 1];
            } else {
                return tableUnHit[dice - 1];
            }
        } else {
            return INVALID;
        }
    }
}
