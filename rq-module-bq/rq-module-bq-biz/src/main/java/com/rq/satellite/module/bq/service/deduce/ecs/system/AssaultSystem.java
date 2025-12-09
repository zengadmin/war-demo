package com.rq.satellite.module.bq.service.deduce.ecs.system;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.rq.satellite.module.bq.controller.admin.command.vo.AssaultParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.PathVO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.ecs.ECSManager;
import com.rq.satellite.module.bq.service.deduce.ecs.component.AssaultComponent;
import com.rq.satellite.module.bq.service.deduce.ecs.component.PositionComponent;
import com.rq.satellite.module.bq.service.deduce.effect.AssaultEffectDTO;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.FacilityDamageService;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.deduce.service.PathService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AssaultSystem implements SystemManager.Initializable {

    /**
     * 突击裁决表,行动结果为AB/CD,A为进攻方损失，B为进行方进退，C为防御方进退，D为防御方损失
     * {进攻方损失,进行方进退(1为退),防御方进退(1为退),防御方损失}
     */
    private static final int[][][] ASSAULT_TABLE = {
            {{2, 1, 0, 0}, {2, 1, 0, 0}, {1, 1, 0, 0}, {1, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}},
            {{2, 1, 0, 0}, {2, 1, 0, 0}, {1, 1, 0, 0}, {0, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}},
            {{2, 1, 0, 0}, {1, 1, 0, 0}, {0, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}},
            {{2, 1, 0, 0}, {1, 1, 0, 0}, {0, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 2}},
            {{1, 1, 0, 0}, {1, 1, 0, 0}, {0, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 3}},
            {{1, 1, 0, 0}, {1, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 3}},
            {{1, 1, 0, 0}, {1, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 3}},
            {{1, 1, 0, 0}, {1, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 3}, {0, 0, 1, 3}},
            {{1, 1, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 3}, {0, 0, 1, 3}, {0, 0, 1, 4}},
            {{0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 1, 0}, {0, 0, 1, 1}, {0, 0, 1, 1}, {0, 0, 1, 2}, {0, 0, 1, 2}, {0, 0, 1, 3}, {0, 0, 1, 3}, {0, 0, 1, 3}, {0, 0, 1, 4}}
    };

    @Resource
    private ProcessChessService processChessService;

    @Resource
    private FacilityDamageService facilityDamageService;

    @Resource
    private PushService pushService;

    @Resource
    private PathService pathService;

    @Resource
    private SystemManager systemManager;

    @Resource
    private ECSManager ecsManager;

    @PostConstruct
    public void registerSelf() {
        systemManager.registerSystem(this);
    }

    @Override
    public void initialize() {
        log.info("AssaultSystem initialized");
    }

    /**
     * Execute assault command using ECS approach
     */
    public void executeAssault(AssaultParamVO param,
                               PositionComponent positionComponent,
                               AssaultComponent assaultComponent) {

        log.debug("执行突击命令，棋子ID: {}", param.getChessId());

        try {
            String targetHexId = param.getTargetHexId();
            ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());

            List<Long> chessIdList = param.getChessIdList() != null ? param.getChessIdList() : new ArrayList<>();

            assaultComponent.setChessIdList(chessIdList);
            List<ProcessChessDO> chessList = processChessService.getProcessChessByIds(chessIdList);

            String names = chessList.stream().map(ProcessChessDO::getChessName).collect(Collectors.joining(","));
            assaultComponent.setAttackChessNames(names);

            // 获取敌方棋子
            List<ProcessChessDO> enemyChess = getEnemyChess(param, processChess, targetHexId);

            if (enemyChess == null || enemyChess.isEmpty()) {
                log.warn("目标六角格无敌方棋子，棋子ID: {}", param.getChessId());
                return;
            }

            Hexagon hexagon = HexagonUtil.getHexagonByMap(targetHexId, param.getMapId());

            // 计算突击方总突击值
            double totalAssaultValue = 0;
            for (ProcessChessDO chessDO : chessList) {
                ChessEntityVO data = chessDO.getData();
                // 无突击属性直接跳过
                if (hasNoAssaultAbility(data)) {
                    continue;
                }

                // 突击值 = 突击属性 * 等级系数 * 战斗力 * (1 + 地图因子) * (1 + 状态因子);
                double assaultValue = data.getAssaultVal() * (data.getCurrentLevel() / data.getMaxLevel()) * 1.0 * 1.0 * 1.0;
                totalAssaultValue += assaultValue;
            }

            if (totalAssaultValue <= 0) {
                totalAssaultValue = 0.1;
            }

            // 计算防御方总突击值
            double enemyAssaultValue = 0;
            for (ProcessChessDO chessDO : enemyChess) {
                ChessEntityVO data = chessDO.getData();
                // 无突击属性直接跳过
                if (hasNoAssaultAbility(data)) {
                    continue;
                }

                // 突击值 = 突击属性 * 等级系数 * 战斗力 * (1 + 地图因子) * (1 + 状态因子);
                double assaultValue = data.getAssaultVal() * (data.getCurrentLevel() / data.getMaxLevel()) * 1.0 * 1.0 * 1.0;
                enemyAssaultValue += assaultValue;
            }

            if (enemyAssaultValue <= 0) {
                enemyAssaultValue = 0.1;
            }

            double ratio = totalAssaultValue / enemyAssaultValue;
            // 骰子1-10，对应0-9的索引
            int randomInt = RandomUtil.randomInt(0, 10);
            int colIndex = getColIndex(ratio);

            int[] result = ASSAULT_TABLE[randomInt][colIndex];

            // 计算攻方损失
            int attackLoss = result[0];
            int attackRetreat = result[1];
            float attackLossLevel = (float) NumberUtil.div(attackLoss, chessList.size(), 2);
            handleAttack(chessList, attackLossLevel, attackRetreat, param, assaultComponent);

            // 计算防御方损失
            int defenseLoss = result[3];
            int defenseRetreat = result[2];
            // 计算平均损失，保留两位小数
            float defenseLossLevel = (float) NumberUtil.div(defenseLoss, enemyChess.size(), 2);
            handleAttack(enemyChess, defenseLossLevel, defenseRetreat, param, assaultComponent);

            // 目标六角格生产设施损失
            Integer facilityDamage = 0;
            if (TerrainEnum.ZS_JZBY.getCode().equals(hexagon.getTerrainCode())
                    || TerrainEnum.ZS_JZBY_CCSS.getCode().equals(hexagon.getTerrainCode())
                    || TerrainEnum.ZS_JZBY_SCSS.getCode().equals(hexagon.getTerrainCode())
                    || TerrainEnum.ZS_PTSN.getCode().equals(hexagon.getTerrainCode())
                    || TerrainEnum.ZS_PTSN_SCSS.getCode().equals(hexagon.getTerrainCode())
                    || TerrainEnum.ZS_PTSN_CCSS.getCode().equals(hexagon.getTerrainCode())
            ) {
                facilityDamage = facilityDamageService.calculateFacilityDamage(processChess, hexagon, CmdCodeEnums.ZS_CMD_ASSAULT.getCode(), true);
            }
            assaultComponent.setFacilityDamage(facilityDamage);

            String enemyChessNames = enemyChess.stream().map(ProcessChessDO::getChessName).collect(Collectors.joining(","));
            assaultComponent.setDefenseChessNames(enemyChessNames);

            // 输出战报
            String resultStr = "";
            if (attackRetreat == 1) {
                resultStr = "突击方退。";
            } else if (defenseRetreat == 1) {
                resultStr = "防御方退。";
            }

            String format = StrUtil.format("{}对六角格{}进行突击，防御方：{}。突击方损失等级：{}，防御方损失等级：{}。{}",
                    assaultComponent.getAttackChessNames() == null ? "" : assaultComponent.getAttackChessNames(),
                    targetHexId, enemyChessNames, attackLoss, defenseLoss, resultStr);

            if (facilityDamage != null && facilityDamage != 0) {
                format = format + "造成设施泄露。";
            }

            log.info("{}", format);
            assaultComponent.setResult(format);

            // 更新组件
            assaultComponent.setAttackType(CmdCodeEnums.ZS_CMD_ASSAULT.getCode());

            log.debug("突击命令执行完成，棋子ID: {}", param.getChessId());
        } catch (Exception e) {
            log.error("执行突击命令时出错，棋子ID: {}", param.getChessId(), e);
        }
    }

    /**
     * Handle assault result using ECS approach
     */
    public void handleAssaultResult(AssaultParamVO param,
                                    PositionComponent positionComponent,
                                    AssaultComponent assaultComponent) {

        log.debug("处理突击命令结果，棋子ID: {}", param.getChessId());

        try {
            if (assaultComponent.isHandled()) {
                return;
            }

            ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());

            // handleAttack方法中已经更新过棋子状态，所以这里不需要更新
            assaultComponent.setChessIdList(null);

            if (StrUtil.isNotBlank(assaultComponent.getResult())) {
                // super.addReport(param, processChess, assaultComponent.getResult());
                log.info("添加战报: {}", assaultComponent.getResult());
            }

            pushAssaultEffect(param, assaultComponent);

            log.debug("突击命令结果处理完成，棋子ID: {}", param.getChessId());
        } catch (Exception e) {
            log.error("处理突击命令结果时出错，棋子ID: {}", param.getChessId(), e);
        }
    }

    /**
     * Validate assault command using ECS approach
     */
    public boolean validateAssault(AssaultParamVO param, AssaultComponent assaultComponent) {
        log.debug("验证突击命令，棋子ID: {}", param.getChessId());

        try {
            String targetHexId = param.getTargetHexId();
            if (targetHexId == null || targetHexId.isEmpty()) {
                log.warn("请选择要突击的六角格，棋子ID: {}", param.getChessId());
                return false;
            }

            Long chessId = param.getChessId();
            ProcessChessDO processChess = processChessService.getProcessChess(chessId);
            String hexId = processChess.getHexId();

            // 计算攻击距离
            int distance = HexagonUtil.distanceBetweenHexNums(hexId, targetHexId);
            if (distance != 1) {
                log.warn("超出攻击范围，棋子ID: {}", param.getChessId());
                return false;
            }

            ChessEntityVO data = processChess.getData();
            if (data.getAssaultVal() == null || data.getAssaultVal() <= 0) {
                log.warn("无突击能力，棋子ID: {}", param.getChessId());
                return false;
            }

            List<Long> chessIdList = param.getChessIdList();
            if (chessIdList != null && !chessIdList.isEmpty()) {
                List<ProcessChessDO> chessList = processChessService.getProcessChessByIds(chessIdList);
                List<Hexagon> hexagons = HexagonUtil.getNeighborsHexagonNum(targetHexId, param.getMapId());
                Set<String> collect = hexagons.stream().map(Hexagon::getId).collect(Collectors.toSet());

                for (ProcessChessDO chessDO : chessList) {
                    Integer deathStatus = chessDO.getDeathStatus();
                    if (DeathStatusEnum.DEATH.getCode().equals(deathStatus)) {
                        log.warn("联合攻击的棋子棋子存在已阵亡的棋子，棋子ID: {}", param.getChessId());
                        return false;
                    }

                    ChessEntityVO props = chessDO.getData();
                    if (props.getAssaultVal() == null || props.getAssaultVal() <= 0) {
                        log.warn("联合攻击的棋子存在无突击能力的棋子，棋子ID: {}", param.getChessId());
                        return false;
                    }

                    String chessHexId = chessDO.getHexId();
                    if (!collect.contains(chessHexId)) {
                        log.warn("联合攻击的棋子必须和目标相邻，棋子ID: {}", param.getChessId());
                        return false;
                    }
                }
            }

            // 生成UUID
            param.setUuid(UUID.randomUUID().toString().replace("-", ""));

            log.debug("突击命令验证通过，棋子ID: {}", param.getChessId());
            return true;
        } catch (Exception e) {
            log.error("验证突击命令时出错，棋子ID: {}", param.getChessId(), e);
            return false;
        }
    }

    /**
     * 是否没有突击属性
     */
    private static boolean hasNoAssaultAbility(ChessEntityVO data) {
        return data.getAssaultVal() == null || data.getAssaultVal() <= 0
                || data.getCurrentLevel() == null || data.getMaxLevel() == null || data.getMaxLevel() == 0;
    }

    private void handleAttack(List<ProcessChessDO> chessList, float attackLoss, int retreat, AssaultParamVO param, AssaultComponent assaultComponent) {
        Map<Long, String> retreatChess = new HashMap<>();
        
        for (ProcessChessDO chessDO : chessList) {
            ChessEntityVO data = chessDO.getData();
            float currentLevel = Math.max(data.getCurrentLevel() - attackLoss, 0);
            data.setCurrentLevel(currentLevel);
            if (currentLevel == 0) {
                chessDO.setDeathStatus(DeathStatusEnum.DEATH.getCode());
            }
            if (retreat == 1) {
                handleRetreat(param, chessDO, retreatChess);
            }

            chessDO.setStatus(ChessStatusEnums.ATTACK.getCode());
            processChessService.updateProcessChessData(chessDO);
            
            if (currentLevel <= 0) {
                // 处理棋子死亡
                log.info("棋子{}死亡", chessDO.getChessName());
            } else {
                retreatChess.put(chessDO.getId(), chessDO.getHexId());
            }
        }
        
        assaultComponent.setRetreatChess(retreatChess);
    }

    private void handleRetreat(AssaultParamVO param, ProcessChessDO chessDO, Map<Long, String> retreatChess) {
        Integer motionForce = chessDO.getData().getMotionForce();
        // 有机动力的需要退
        if (motionForce != null && motionForce > 0) {
            // 需要退出当前六角格,随机到周围的六角格
            List<Hexagon> hexagons = HexagonUtil.getNeighborsHexagonNum(chessDO.getHexId(), param.getMapId());
            int size = hexagons.size();
            for (int i = 0; i < size; i++) {
                if (hexagons.isEmpty()) {
                    break;
                }
                Hexagon hexagon = hexagons.get(RandomUtil.randomInt(0, hexagons.size()));
                MoveParamVO moveParamVO = new MoveParamVO();
                moveParamVO.setProcessId(param.getProcessId()).setChessId(chessDO.getId())
                        .setDeductionType(param.getDeductionType());
                List<String> endHexagonList = new LinkedList<>();
                endHexagonList.add(chessDO.getHexId());
                endHexagonList.add(hexagon.getId());
                moveParamVO.setEndHexagonList(endHexagonList);
                // 寻找路径是否能到达
                PathVO path = pathService.findPath(moveParamVO);
                Hexagon realyEndHexagon = path.getRealyEndHexagon();
                if (realyEndHexagon == null || !hexagon.getId().equals(realyEndHexagon.getId())) {
                    // 实际到达的六角格不是目标六角格，此六角格不可达
                    hexagons.remove(hexagon);
                    continue;
                }
                // 退到的六角格
                chessDO.setHexId(hexagon.getId());
                retreatChess.put(chessDO.getId(), hexagon.getId());
                break;
            }
            log.info("{}-{}退", chessDO.getChessName(), chessDO.getId());
        }
    }

    private int getColIndex(double ratio) {
        if (ratio <= 0.5) {
            return 0;
        } else if (ratio <= 0.75) {
            return 1;
        } else if (ratio <= 1) {
            return 2;
        } else if (ratio <= 1.25) {
            return 3;
        } else if (ratio <= 1.5) {
            return 4;
        } else if (ratio <= 1.75) {
            return 5;
        } else if (ratio <= 2) {
            return 6;
        } else if (ratio <= 2.5) {
            return 7;
        } else if (ratio <= 3) {
            return 8;
        } else if (ratio <= 3.5) {
            return 9;
        } else if (ratio <= 4) {
            return 10;
        } else { // 大于等于4.5的情况
            return 10;
        }
    }

    private List<ProcessChessDO> getEnemyChess(AssaultParamVO param, ProcessChessDO processChess, String targetHexId) {
        // 这是一个简化的实现，实际应该根据业务逻辑获取敌方棋子
        // 在真实实现中，这会查询数据库或其他数据源来获取敌方棋子
        return new ArrayList<>();
    }

    private void pushAssaultEffect(AssaultParamVO param, AssaultComponent assaultComponent) {
        try {
            PushDTO pushDTO = new PushDTO();
            pushDTO.setProcessId(param.getProcessId());
            pushDTO.setMapType(param.getDeductionType());
            List<String> campCodeList = new ArrayList<>();
            // 有后退的指令，需要三方都推送
            campCodeList.add(CampEnum.ADMIN.getCode());
            campCodeList.add(CampEnum.RED.getCode());
            campCodeList.add(CampEnum.BLUE.getCode());
            pushDTO.setCampCodeList(campCodeList);

            AssaultEffectDTO assaultEffectDTO = new AssaultEffectDTO();
            assaultEffectDTO.setChessId(param.getChessId());
            assaultEffectDTO.setTargetHexId(assaultComponent.getTargetHexId());
            assaultEffectDTO.setAttackChessNames(assaultComponent.getAttackChessNames());
            assaultEffectDTO.setDefenseChessNames(assaultComponent.getDefenseChessNames());
            assaultEffectDTO.setResult(assaultComponent.getResult());
            assaultEffectDTO.setFacilityDamage(assaultComponent.getFacilityDamage());

            pushDTO.setPushData(assaultEffectDTO);
            pushDTO.setPushCode(WebsocketCodeEnum.ASSAULT.getCode());
            pushService.pushData(pushDTO);

            log.debug("推送突击效果完成，棋子ID: {}", param.getChessId());
        } catch (Exception e) {
            log.error("推送突击效果时出错，棋子ID: {}", param.getChessId(), e);
        }
    }
}