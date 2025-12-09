package com.rq.satellite.module.bq.service.deduce.handler.zs.attack;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.ArtilleryParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.dto.ArtilleryLossVO;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.ArtilleryEffectDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.CarDamageService;
import com.rq.satellite.module.bq.service.deduce.service.FacilityDamageService;
import com.rq.satellite.module.bq.service.deduce.service.PersonalDamageService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 炮击处理
 */
@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_ARTILLERY)
public class ArtilleryCmdHandler extends AbstractBusinessHandler<ArtilleryParamVO> {
    // 炮兵子类型
    private static final String MORTAR_LIGHT = "MORTAR_LIGHT";
    private static final String MORTAR_MEDIUM = "MORTAR_MEDIUM";
    private static final String HOWITZER_LIGHT = "HOWITZER_LIGHT";
    private static final String HOWITZER_MEDIUM = "HOWITZER_MEDIUM";
    private static final String HOWITZER_HEAVY = "HOWITZER_HEAVY";

    // 裁决结果类型
    private static final String RESULT_HIT = "命中";
    private static final String RESULT_SCATTER_1 = "散1";
    private static final String RESULT_SCATTER_2 = "散2";

    @Resource
    private ProcessChessService processChessService;
    @Resource
    private CarDamageService carDamageService;
    @Resource
    private FacilityDamageService facilityDamageService;
    @Resource
    private PersonalDamageService personalDamageService;


    @Override
    public void executeCommand(ArtilleryParamVO param) {
        try {
            // 1. 参数校验
            if (param == null || param.getChessId() == null || param.getMapId() == null || param.getTargetHexagon() == null) {
                log.error("炮击参数缺失: {}", param);
                return;
            }
            // 2. 获取炮兵棋子
            ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
            if (processChess == null) {
                log.warn("炮兵棋子不存在，chessId: {}", param.getChessId());
                return;
            }
            ChessEntityVO chessProps = processChess.getData();
            if (chessProps == null) {
                log.error("炮兵棋子属性为空，chessId: {}", param.getChessId());
                return;
            }
            //炮兵类型
            String artilleryTypeStr = chessProps.getArtilleryType();
            // 炮口径
            String artilleryCaliberStr = chessProps.getArtilleryCaliber();
            String targetHexId = param.getTargetHexagon();
            Long mapId = param.getMapId();

            if (artilleryTypeStr == null || artilleryCaliberStr == null) {
                log.error("炮兵类型或口径为空，chessId: {}", param.getChessId());
                return;
            }

            // 3. 构建完整炮兵类型 key
            String fullArtilleryKey = buildFullArtilleryKey(artilleryTypeStr, artilleryCaliberStr);

            // 4. 掷骰子（1~10）
            int dice = new Random().nextInt(10) + 1;
            log.info("炮击掷骰子结果: {}, 炮兵类型: {}, 口径: {}, 目标格: {}", dice, artilleryTypeStr, artilleryCaliberStr, targetHexId);

            // 5. 查【炮击情况裁决表】→ 命中 / 散1 / 散2
            String situationResult = resolveArtillerySituation(artilleryTypeStr, dice);
            if (situationResult == null) {
                log.error("无法解析炮击情况，类型: {}", artilleryTypeStr);
                return;
            }

            // 6. 确定实际命中格
            String actualHitHexId = targetHexId;
            if (RESULT_SCATTER_1.equals(situationResult)) {
                List<Hexagon> neighbors = HexagonUtil.getNeighborsHexagonNum(targetHexId, mapId);
                if (!neighbors.isEmpty()) {
                    actualHitHexId = neighbors.get(new Random().nextInt(neighbors.size())).getId();
                } else {
                    log.warn("散1偏移格为空，回退至目标格");
                }
            } else if (RESULT_SCATTER_2.equals(situationResult)) {
                List<Hexagon> region = HexagonUtil.getRegionCube(targetHexId, 2);
                if (!region.isEmpty()) {
                    List<String> hexIds = region.stream().map(Hexagon::getId).collect(Collectors.toList());
                    actualHitHexId = hexIds.get(new Random().nextInt(hexIds.size()));
                } else {
                    log.warn("散2偏移区域为空，回退至目标格");
                }
            }
            param.setActualHitHexId(actualHitHexId);
            boolean isDirectHit = targetHexId.equals(actualHitHexId);
            log.info("炮击情况: {}, 实际命中格: {}, 是否直接命中: {}", situationResult, actualHitHexId, isDirectHit);
            // 调用设施裁决流程
            Integer facilityDamage = 0;
            if (null != actualHitHexId) {
                Hexagon hexagon = HexagonUtil.getHexagonByMap(actualHitHexId, param.getMapId());
                if (TerrainEnum.ZS_JZBY.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_JZBY_CCSS.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_JZBY_SCSS.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_PTSN.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_PTSN_SCSS.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_PTSN_CCSS.getCode().equals(hexagon.getTerrainCode())
                ) {
                    facilityDamage = facilityDamageService.calculateFacilityDamage(processChess, hexagon, param.getCmdCode(), true);
                }
            }
            param.setFacilityDamage(facilityDamage);
            // 7. 获取敌方单位
            List<ProcessChessDO> enemyUnits = super.getEnemyChess(param, processChess, actualHitHexId);
            if (enemyUnits.isEmpty()) {
                log.info("实际命中格 {} 中无敌方单位", actualHitHexId);
                return;
            }
            //裁决结果
            String damageResult = lookupDamageResult(dice, fullArtilleryKey, isDirectHit);
            List<ProcessChessDO> processChessDieList = new ArrayList<>();
            // 8. 对每个敌方单位应用伤害裁决
            List<ArtilleryLossVO> artilleryLossList = new ArrayList<>();
            for (ProcessChessDO enemy : enemyUnits) {
                // 修正裁决结果
                Integer damageResultTemp = null;
                if (ChessSmallTypeEnums.isPersonal(enemy.getChessType())) {
                    // 调用人员裁决流程
                    damageResultTemp = personalDamageService.calculatePersonalDamage(enemy, param.getMapId());
                    handleDamageResult(artilleryLossList, enemy, damageResult, processChessDieList, damageResultTemp);
                    processChessService.updateProcessChessData(enemy);
                } else if (ChessSmallTypeEnums.isCar(enemy.getChessType())) {
                    // 调用车辆裁决流程
                    damageResultTemp = carDamageService.calculateCarDamage(enemy, param.getMapId());
                    handleDamageResult(artilleryLossList, enemy, damageResult, processChessDieList, damageResultTemp);
                    processChessService.updateProcessChessData(enemy);
                }
                if (damageResult != null) {
                    log.info("对敌方单位 {} 应用裁决结果: '{}', 位于格 {}", enemy.getId(), damageResult, actualHitHexId);
                }
            }
            param.setProcessChessDieList(processChessDieList);
            param.setArtilleryLossList(artilleryLossList);
        } catch (Exception e) {
            log.error("炮击裁决执行异常", e);
        }
    }

    /**
     * 处理伤害结果的公共方法
     */
    private void handleDamageResult(List<ArtilleryLossVO> artilleryLossList, ProcessChessDO enemy, String damageResult, List<ProcessChessDO> processChessDieList, Integer damageResultTemp) {
        ChessEntityVO chessProps = enemy.getData();
        if ("被压制".equals(damageResult) || "1".equals(damageResult) || "2".equals(damageResult)) {
            enemy.setSpecialStatus(1);
        }
        if ("1".equals(damageResult) || "2".equals(damageResult)) {
            ArtilleryLossVO artilleryLossVO = new ArtilleryLossVO();
            artilleryLossVO.setChessId(enemy.getId());
            artilleryLossVO.setChessName(enemy.getChessName());
            Float currentLevel = chessProps.getCurrentLevel();
            int lossLevel = damageResultTemp + ("1".equals(damageResult) ? 1 : 2);
            if (lossLevel < 0) {
                //纠正负的损失等级
                lossLevel = 0;
            }
            currentLevel = currentLevel - lossLevel;
            chessProps.setCurrentLevel(currentLevel);
            artilleryLossVO.setLossLevel(lossLevel);
            artilleryLossList.add(artilleryLossVO);
            if (currentLevel < 0) {
                enemy.setDeathStatus(DeathStatusEnum.DEATH.getCode());
                processChessDieList.add(enemy);
            }
        }
    }

    /**
     * 构建完整炮兵类型 key（如 MORTAR_LIGHT）
     */
    private String buildFullArtilleryKey(String type, String caliber) {
        if ("迫击".equals(type)) {
            if ("轻型".equals(caliber)) return MORTAR_LIGHT;
            if ("中型".equals(caliber)) return MORTAR_MEDIUM;
            throw new IllegalArgumentException("迫击炮不支持重型口径");
        } else if ("榴弹".equals(type)) {
            if ("轻型".equals(caliber)) return HOWITZER_LIGHT;
            if ("中型".equals(caliber)) return HOWITZER_MEDIUM;
            if ("重型".equals(caliber)) return HOWITZER_HEAVY;
            throw new IllegalArgumentException("榴弹炮口径无效: " + caliber);
        } else {
            throw new IllegalArgumentException("未知炮兵类型: " + type);
        }
    }

    /**
     * 根据炮兵类型（仅“迫击”/“榴弹”）和骰子值查【炮击情况裁决表】
     */
    private String resolveArtillerySituation(String artilleryType, int dice) {
        if ("迫击".equals(artilleryType)) {
            if (dice <= 5) return RESULT_HIT;
            else if (dice <= 8) return RESULT_SCATTER_1;
            else return RESULT_SCATTER_2;
        } else if ("榴弹".equals(artilleryType)) {
            if (dice <= 7) return RESULT_HIT;
            else return RESULT_SCATTER_1;
        }
        return null;
    }

    /**
     * 查【炮击命中裁决表】或【炮兵散布打击裁决表】
     */
    private String lookupDamageResult(int dice, String fullArtilleryKey, boolean isDirectHit) {
        // 命中裁决表（直接命中）
        Map<String, String[]> hitTable = new HashMap<>();
        hitTable.put(MORTAR_LIGHT, new String[]{"无效", "无效", "无效", "无效", "被压制", "被压制", "被压制", "1", "1", "2"});
        hitTable.put(MORTAR_MEDIUM, new String[]{"无效", "无效", "被压制", "被压制", "被压制", "1", "1", "1", "2", "2"});
        hitTable.put(HOWITZER_LIGHT, new String[]{"被压制", "被压制", "被压制", "被压制", "被压制", "被压制", "1", "1", "1", "2"});
        hitTable.put(HOWITZER_MEDIUM, new String[]{"被压制", "被压制", "被压制", "被压制", "1", "1", "1", "2", "2", "2"});
        hitTable.put(HOWITZER_HEAVY, new String[]{"被压制", "被压制", "1", "1", "1", "2", "2", "2", "2", "2"});

        // 散布打击裁决表（偏移命中）
        Map<String, String[]> scatterTable = new HashMap<>();
        scatterTable.put(MORTAR_LIGHT, new String[]{"无效", "无效", "无效", "无效", "无效", "无效", "无效", "无效", "无效", "被压制"});
        scatterTable.put(MORTAR_MEDIUM, new String[]{"无效", "无效", "无效", "无效", "无效", "无效", "无效", "无效", "被压制", "被压制"});
        scatterTable.put(HOWITZER_LIGHT, new String[]{"无效", "无效", "无效", "无效", "无效", "无效", "被压制", "被压制", "被压制", "被压制"});
        scatterTable.put(HOWITZER_MEDIUM, new String[]{"无效", "无效", "无效", "无效", "无效", "被压制", "被压制", "被压制", "被压制", "1"});
        scatterTable.put(HOWITZER_HEAVY, new String[]{"无效", "无效", "无效", "被压制", "被压制", "被压制", "被压制", "被压制", "1", "2"});

        Map<String, String[]> table = isDirectHit ? hitTable : scatterTable;
        String[] results = table.get(fullArtilleryKey);
        if (results == null || dice < 1 || dice > 10) {
            log.warn("裁决表未覆盖: key={}, dice={}", fullArtilleryKey, dice);
            return "无效";
        }
        return results[dice - 1];
    }


    @Override
    public void commandResult(ArtilleryParamVO param) {
        // 3. 攻击方状态更新
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        // 1推送炮击效果
        pushArtilleryEffect(param);
        // 推送战报
        String reportMsg = getReportMsg(param, attacker);
        super.addReport(param, attacker, reportMsg);
        //添加推演统计
        processReportStatisticsService.addStatistics(param);
        // 2. 死亡棋子处理
        if (param.getProcessChessDieList() != null && !param.getProcessChessDieList().isEmpty()) {
            param.getProcessChessDieList().forEach(processChess -> {
                super.handlerChessDie(param, processChess);
            });
        }
        attacker.setStatus(ChessStatusEnums.ATTACK.getCode());
        processChessService.updateProcessChessData(attacker);
    }

    @Override
    protected CommonResult cmdValidate(ArtilleryParamVO param) {
        // 1. 获取攻击方
        ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
        if (attacker == null) {
            return CommonResult.error(1, "攻击方不存在");
        }
        if (ObjectUtil.isEmpty(param.getTargetHexagon())) {
            return CommonResult.error(2, "炮击六角格为空");
        }
        // 2. 删除命令
        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(ArtilleryParamVO param) {
        super.addCommand(param);
        return CommonResult.success();
    }

    /**
     * 炮击效果推送
     *
     * @param param
     */
    private void pushArtilleryEffect(ArtilleryParamVO param) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(param.getCampCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        ArtilleryEffectDTO artilleryEffectDTO = new ArtilleryEffectDTO();
        artilleryEffectDTO.setChessId(param.getChessId());
        artilleryEffectDTO.setTargetHexagon(param.getTargetHexagon());
        artilleryEffectDTO.setChessHexId(param.getChessHexId())
                .setActualHitHexId(param.getActualHitHexId())
                .setAttackType(param.getCmdCode());
        pushDTO.setPushData(artilleryEffectDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.ARTILLERY_ATTACK.getCode());
        pushService.pushData(pushDTO);
    }

    public String getReportMsg(ArtilleryParamVO param, ProcessChessDO attacker) {
        String targetHexId = param.getTargetHexId();
        String actualHitHexId = param.getActualHitHexId();
        List<ArtilleryLossVO> artilleryLossList = param.getArtilleryLossList();

        StringBuilder lossDesc = new StringBuilder();
        if (artilleryLossList != null && !artilleryLossList.isEmpty()) {
            lossDesc.append("造成的损失单位为：");
            for (int i = 0; i < artilleryLossList.size(); i++) {
                ArtilleryLossVO loss = artilleryLossList.get(i);
                if (i > 0) {
                    lossDesc.append("、");
                }
                lossDesc.append(String.format("%s（损失%d级）", loss.getChessName(), loss.getLossLevel()));
            }
        } else {
            lossDesc.append("未造成敌方单位损失");
        }
        String str = String.format(
                "%s执行炮击，目标六角格为%s。实际命中六角格为%s，%s。",
                attacker.getChessName(),
                targetHexId,
                actualHitHexId,
                lossDesc.toString()
        );
        if (null != param.getFacilityDamage()&&param.getFacilityDamage() != 0) {
            str = str + "造成设施泄露。";
        }
        return str;
    }
}
