package com.rq.satellite.module.bq.service.deduce.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.LightWeaponParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import com.rq.satellite.module.bq.enums.TerrainEnum;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.*;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class WeaponServiceImpl implements WeaponService {
    @Resource
    private PersonalDamageService personalDamageService;
    @Resource
    private CarDamageService carDamageService;
    @Resource
    public ProcessChessService processChessService;
    @Resource
    private FacilityDamageService facilityDamageService;

    @Override
    public void executeWeaponCmd(LightWeaponParamVO param, Integer baseFirepower) {
        try {
            ProcessChessDO attacker = processChessService.getProcessChess(param.getChessId());
            ProcessChessDO target = processChessService.getProcessChess(param.getTargetChessId());
            ChessEntityVO attackerProps = processChessService.getChessProps(attacker.getProcessId(), attacker.getId());
            // 1. 获取射距
            int distance = HexagonUtil.distanceBetweenHexNums(attacker.getHexId(), target.getHexId());
            if (baseFirepower == 0) {
                log.debug("射距 {} 超出有效火力范围", distance);
                return;
            }
            // 3. 计算等级修正系数 (现有等级 / 最大等级)
            Float currentLevel = attackerProps.getCurrentLevel();
            Integer maxLevel = attackerProps.getMaxLevel();
            // 士气等级
            Integer moraleLevel = attackerProps.getMoraleLevel();
            // 4. 计算士气战斗力系数
            double moraleModifier = MoraleEffectUtil.getMoraleEffect(moraleLevel).combatValueMultiplier;
            // 5. 计算最终火力值
            double finalFirepowerDouble = baseFirepower * currentLevel/maxLevel * moraleModifier;
            int finalFirepower = (int) Math.floor(finalFirepowerDouble); // 向下取整
            log.debug("轻武器射击：基础火力={}，等级修正={}，士气修正={}，最终火力={}", baseFirepower, currentLevel, moraleModifier, finalFirepower);
            // 6. 如果最终火力小于等于0，则视为未命中
            if (finalFirepower <= 0) {
                log.debug("最终火力为0或负，射击失败");
                return;
            }
            // 7. 裁决伤害（根据目标类型）
            ChessEntityVO targetProps = processChessService.getChessProps(target.getProcessId(), target.getId());
            String targetType = targetProps.getType();
            int damageLevel = 0;
            Integer damageResult = 0;
            if (ChessSmallTypeEnums.isPersonal(targetType)) {
                // 人员裁决
                int tableFirepower = RandomUtil.randomInt(1, 10); // 随机数截取为1~10
                int diceIndex = Math.min(finalFirepower, 12) - 1; // 转为0~11索引
                int result = PERSONNEL_DECISION_TABLE[tableFirepower - 1][diceIndex];
                if (result == 1) {
                    // 检查是否已压制：若是，则额外+1级损耗
                    //棋子是否压制
                    boolean alreadySuppressed = target.getSpecialStatus().equals(1);
                    if (alreadySuppressed) {
                        damageLevel = 1; // 额外1级损耗
                    }
                } else if (result >= 2) {
                    damageLevel = result - 1; // 2→1级损，3→2级损...
                }
                //人员修正裁决
                damageResult = personalDamageService.calculatePersonalDamage(target, param.getMapId());
            } else if (ChessSmallTypeEnums.isCar(targetType)) {
                // 车辆裁决
                int tableFirepower = RandomUtil.randomInt(1, 10); // 随机数截取为1~10
                int diceForVehicle = Math.min(finalFirepower, 9); // 车辆表最大骰子9
                int result = VEHICLE_DECISION_TABLE[tableFirepower - 1][diceForVehicle - 1];
                if (result == 1) {
                    // 车辆：重复压制不加损耗
                } else if (result >= 2) {
                    damageLevel = result - 1;
                }
                // 车辆修正裁决
                damageResult = carDamageService.calculateCarDamage(target, param.getMapId());
            } else {
                log.warn("不支持的目标类型: {}", targetType);
                return;
            }
            // 调用设施裁决流程
            Hexagon hexagon = HexagonUtil.getHexagonByMap(target.getHexId(), param.getMapId());
            Integer facilityDamage  = 0;
            if(null!=hexagon){
                if (TerrainEnum.ZS_JZBY.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_JZBY_CCSS.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_JZBY_SCSS.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_PTSN.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_PTSN_SCSS.getCode().equals(hexagon.getTerrainCode())
                        || TerrainEnum.ZS_PTSN_CCSS.getCode().equals(hexagon.getTerrainCode())
                ) {
                    facilityDamage = facilityDamageService.calculateFacilityDamage(attacker,hexagon, param.getCmdCode(), true);
                }
            }
            param.setFacilityDamage(facilityDamage);
            // 8. 应用伤害结果（如：更新士气、状态、等级等）
            applyDamageResult(param,target, damageResult, damageLevel);
            log.info("轻武器射击成功：攻击方={}，目标={}，最终火力={}, 伤害修正={}", attacker.getChessName(), target.getChessName(), finalFirepower, damageResult);
        } catch (Exception e) {
            log.error("轻武器射击执行异常", e);
        }
    }

    private void applyDamageResult(LightWeaponParamVO param,ProcessChessDO target, Integer damageResult, int damageLevel) {
        ChessEntityVO props = processChessService.getChessProps(target.getProcessId(), target.getId());
        //棋子当前等级
        Float currentLevel = props.getCurrentLevel();
        Integer lossLevel = damageResult + damageLevel;
        if(lossLevel<0){
            //纠正损失等级
            lossLevel = 0;
        }
        currentLevel = currentLevel - lossLevel;

        // 伤害结果 = 伤害等级 + 损失等级
        param.setLossLevel(lossLevel);
        props.setCurrentLevel(currentLevel);
        processChessService.updateChessProps(props);
        if (currentLevel < 0) {
            ProcessChessDO processChess = processChessService.getProcessChess(target.getId());
            processChess.setDeathStatus(DeathStatusEnum.DEATH.getCode());
            processChessService.updateProcessChessData(processChess);
        }
    }

    //0 = 无效
    //1 = 压制
    //≥2 = 损耗等级（如 2 表示 1 级损耗，3 表示 2 级损耗）
    //人员裁决表
    private static final int[][] PERSONNEL_DECISION_TABLE = {
            // 火力值 1~10 行，骰子 1~12 列（索引 0~11 对应骰子 1~12）
            {0, 0, 0, 0, 0, 0, 1, 1, 1, 2, 2, 2}, {0, 0, 0, 0, 0, 1, 1, 1, 2, 2, 2, 2}, {0, 0, 0, 0, 1, 1, 1, 2, 2, 2, 2, 3}, {0, 0, 0, 1, 1, 1, 2, 2, 2, 2, 3, 3}, {0, 0, 0, 1, 1, 2, 2, 2, 2, 3, 3, 3}, {0, 0, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3}, {0, 0, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4}, {0, 1, 1, 2, 2, 2, 3, 3, 3, 3, 4, 4}, {0, 1, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4}, {1, 1, 2, 2, 3, 3, 3, 3, 4, 4, 4, 5}};
    // 车辆裁决表
    private static final int[][] VEHICLE_DECISION_TABLE = {{0, 0, 0, 0, 0, 1, 1, 1, 1}, // 火力=1（骰子1~9）
            {0, 0, 0, 0, 1, 1, 1, 1, 2}, {0, 0, 0, 1, 1, 1, 2, 2, 2}, {0, 0, 1, 1, 1, 2, 2, 2, 2}, {0, 0, 1, 1, 2, 2, 2, 2, 2}, {0, 1, 1, 2, 2, 2, 2, 2, 2}, {1, 1, 2, 2, 2, 2, 2, 2, 3}, {1, 2, 2, 2, 2, 2, 2, 2, 3}, {2, 2, 2, 2, 2, 2, 2, 3, 3}, {2, 2, 2, 2, 3, 3, 3, 3, 3}};

}
