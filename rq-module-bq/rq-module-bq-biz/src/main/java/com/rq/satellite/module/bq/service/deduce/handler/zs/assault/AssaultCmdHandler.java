package com.rq.satellite.module.bq.service.deduce.handler.zs.assault;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.AssaultParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.PathVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.FacilityDamageService;
import com.rq.satellite.module.bq.service.deduce.service.PathService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_ASSAULT)
public class AssaultCmdHandler extends AbstractBusinessHandler<AssaultParamVO> {

    @Resource
    private PathService pathService;
    @Resource
    private FacilityDamageService facilityDamageService;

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

    @Override
    public void executeCommand(AssaultParamVO param) {
        // 首先查询redis中是否还存在当前突击指令,不存在则说明已经联合突击计算过了，不再处理
        BaseCmdParam command = deduceCommandCacheService.getCommand(param.getProcessId(), param.getTaskId());
        if (command == null) {
            param.setHandled(true);
            return;
        }

        String targetHexId = param.getTargetHexId();
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());

        List<BaseCmdParam> commandList = getCommandList(param);

        String uuid = param.getUuid();

        // 获取当前uuid下的突击指令
        List<Long> chessIdList = commandList.stream()
                .filter(item -> {
                    if (item instanceof AssaultParamVO) {
                        AssaultParamVO assaultItem = (AssaultParamVO) item;
                        return CmdCodeEnums.ZS_CMD_ASSAULT.getCode().equals(assaultItem.getCmdCode())
                                && uuid.equals(assaultItem.getUuid());
                    }
                    return false;
                }).map(BaseCmdParam::getChessId)
                .collect(Collectors.toList());


        param.setChessIdList(chessIdList);
        List<ProcessChessDO> chessList = processChessService.getProcessChessByIds(chessIdList);

        String names = chessList.stream().map(ProcessChessDO::getChessName).collect(Collectors.joining(","));
        param.setAttackChessNames(names);

        List<ProcessChessDO> enemyChess = getEnemyChess(param, processChess, targetHexId);
        if (enemyChess == null || enemyChess.isEmpty()) {
            log.info("无攻击目标");
            String format = StrUtil.format("{}对六角格{}进行突击，该六角格无敌方棋子",
                    param.getAttackChessNames(), targetHexId);
            param.setResult(format);
            return;
        }
        Map<Long, String> retreatChess = param.getRetreatChess();
        if (retreatChess == null) {
            retreatChess = new HashMap<>();
            param.setRetreatChess(retreatChess);
        }

        // 攻击方突击值
        double totalAssaultValue = 0.0;
        for (ProcessChessDO chessDO : chessList) {
            ChessEntityVO data = chessDO.getData();
            if (hasNoAssaultAbility(data)) {
                continue;
            }
            double combatCapability = getCombatCapabilityFactor(data.getMoraleLevel());
            double assaultValue = (data.getAssaultVal() * data.getCurrentLevel() * 1.0 / data.getMaxLevel()) * combatCapability;
            totalAssaultValue += assaultValue;
        }
        // 防御方突击值
        Hexagon hexagon = HexagonUtil.getHexagonByMap(targetHexId, param.getMapId());
        double mapFactor = 0.0;

        if (TerrainEnum.ZS_JGSN.getCode().equals(hexagon.getTerrainCode())
                || TerrainEnum.ZS_PTSN.getCode().equals(hexagon.getTerrainCode())
                || TerrainEnum.ZS_PTSN_SCSS.getCode().equals(hexagon.getTerrainCode())
                || TerrainEnum.ZS_PTSN_CCSS.getCode().equals(hexagon.getTerrainCode())
        ) {
            mapFactor = 0.8;
        }
        double enemyAssaultValue = 0.0;
        List<ProcessChessDO> builderChess = new LinkedList<>();
        for (ProcessChessDO enemyChessDO : enemyChess) {
            ChessEntityVO data = enemyChessDO.getData();
            if (ChessSmallTypeEnums.isFacility(enemyChessDO.getChessType())) {
                builderChess.add(enemyChessDO);
            }
            // 技能值、等级、士气等级为空无法计算
            if (hasNoAssaultAbility(data)) {
                continue;
            }
            double combatCapability = getCombatCapabilityFactor(data.getMoraleLevel());
            double statusFactor = 0.0;
            if (ChessStatusEnums.HIDE.getCode().equals(enemyChessDO.getStatus())) {
                statusFactor = 0.5;
            }
            double assaultValue = (data.getAssaultVal() * data.getCurrentLevel() * 1.0 / data.getMaxLevel())
                    * combatCapability * (1 + mapFactor) * (1 + statusFactor);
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
        handleAttack(chessList, attackLossLevel, attackRetreat, param);

        //计算防御方损失
        int defenseLoss = result[3];
        int defenseRetreat = result[2];
        // 计算平均损失，保留两位小数
        float defenseLossLevel = (float) NumberUtil.div(defenseLoss, enemyChess.size(), 2);
        handleAttack(enemyChess, defenseLossLevel, defenseRetreat, param);

        // 目标六角格生产设施损失
//        if (!builderChess.isEmpty()) {
//            for (ProcessChessDO chessDO : builderChess) {
//                facilityDamageService.calculateFacilityDamage(chessDO, CmdCodeEnums.ZS_CMD_ASSAULT.getCode(), true);
//            }
//        }
        //目标六角格地形,调用设备裁决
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
        param.setFacilityDamage(facilityDamage);
        String enemyChessNames = enemyChess.stream().map(ProcessChessDO::getChessName).collect(Collectors.joining(","));
        param.setDefenseChessNames(enemyChessNames);
        // 输出战报
        String resultStr = "";
        if (attackRetreat == 1) {
            resultStr = "突击方退。";
        } else if (defenseRetreat == 1) {
            resultStr = "防御方退。";
        }
        String format = StrUtil.format("{}对六角格{}进行突击，防御方：{}。突击方损失等级：{}，防御方损失等级：{}。{}",
                null == param.getAttackChessNames() ? "" : param.getAttackChessNames(), targetHexId, enemyChessNames, attackLoss, defenseLoss, resultStr);
        if(null!=param.getFacilityDamage()&&param.getFacilityDamage()!=0){
            format = format + "造成设施泄露。";
        }
        log.info("{}", format);
        param.setResult(format);
        // 删除uuid相同的突击指令，避免后续重复执行
        for (Long chessId : chessIdList) {
            AssaultParamVO chessParam = new AssaultParamVO();
            chessParam.setProcessId(param.getProcessId());
            chessParam.setTaskId(chessId + "");
            super.deleteCommand(chessParam);
        }
    }

    /**
     * 是否没有突击属性
     *
     */
    private static boolean hasNoAssaultAbility(ChessEntityVO data) {
        return data.getAssaultVal() == null || data.getAssaultVal() <= 0
                || data.getCurrentLevel() == null || data.getMaxLevel() == null || data.getMaxLevel() == 0;
    }

    private void handleAttack(List<ProcessChessDO> chessList, float attackLoss, int retreat, AssaultParamVO param) {
        for (ProcessChessDO chessDO : chessList) {
            ChessEntityVO data = chessDO.getData();
            float currentLevel = Math.max(data.getCurrentLevel() - attackLoss, 0);
            data.setCurrentLevel(currentLevel);
            if (currentLevel == 0) {
                chessDO.setDeathStatus(DeathStatusEnum.DEATH.getCode());
            }
            if (retreat == 1) {
                handleRetreat(param, chessDO);
            }

            chessDO.setStatus(ChessStatusEnums.ATTACK.getCode());
            processChessService.updateProcessChessData(chessDO);
            if (currentLevel <= 0) {
                AssaultParamVO assaultParamVO = new AssaultParamVO();
                assaultParamVO.setProcessId(param.getProcessId())
                        .setDeductionType(param.getDeductionType())
                        .setTaskId(chessDO.getId() + "");
                handlerChessDie(assaultParamVO, chessDO);
            } else {
                param.getRetreatChess().put(chessDO.getId(), chessDO.getHexId());
            }

        }
    }

    private void handleRetreat(AssaultParamVO param, ProcessChessDO chessDO) {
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
                List<ProcessChessDO> enemyChess = getEnemyChess(param, chessDO, hexagon.getId());
                if (!enemyChess.isEmpty()) {
                    // 退到的六角格有敌人
                    continue;
                }
                // 退到的六角格
                chessDO.setHexId(hexagon.getId());
                break;
            }
            log.info("{}-{}退", chessDO.getChessName(), chessDO.getId());
            // 击退的棋子删除指令
            AssaultParamVO chessParam = new AssaultParamVO();
            chessParam.setProcessId(param.getProcessId());
            chessParam.setTaskId(chessDO.getId() + "");
            deleteCommand(chessParam);
        }
    }

    /**
     * 获取列索引
     *
     */
    private int getColIndex(double ratio) {
        if (ratio <= 0.2) {
            return 0;
        } else if (ratio <= 0.5) {
            return 1;
        } else if (ratio <= 0.8) {
            return 2;
        } else if (ratio <= 1) {
            return 3;
        } else if (ratio <= 1.5) {
            return 4;
        } else if (ratio <= 2) {
            return 5;
        } else if (ratio <= 2.5) {
            return 6;
        } else if (ratio <= 3) {
            return 7;
        } else if (ratio <= 3.5) {
            return 8;
        } else if (ratio <= 4) {
            return 9;
        } else { // 大于等于4.5的情况
            return 10;
        }
    }

    @Override
    public void commandResult(AssaultParamVO param) {
        if (param.isHandled()) {
            return;
        }
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        // handleAttack方法中已经更新过棋子状态，所以这里不需要更新
        param.setChessIdList(null);
        if (StrUtil.isNotBlank(param.getResult())) {
            super.addReport(param, processChess, param.getResult());
        }
        pushWebsocket(param);
    }

    private void pushWebsocket(AssaultParamVO param) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        //有后退的指令，需要三方都推送
        campCodeList.add(CampEnum.ADMIN.getCode());
        campCodeList.add(CampEnum.RED.getCode());
        campCodeList.add(CampEnum.BLUE.getCode());
        pushDTO.setCampCodeList(campCodeList);
        param.setAttackType(CmdCodeEnums.ZS_CMD_ASSAULT.getCode());
        pushDTO.setPushData(param);
        pushDTO.setPushCode(WebsocketCodeEnum.ASSAULT.getCode());
        pushService.pushData(pushDTO);
    }


    @Override
    protected CommonResult cmdValidate(AssaultParamVO param) {
        String targetHexId = param.getTargetHexId();
        if (targetHexId == null || targetHexId.isEmpty()) {
            return CommonResult.error(CmdCodeEnums.ZS_CMD_ASSAULT.getOrder(), "请选择要突击的六角格");
        }
        Long chessId = param.getChessId();
        ProcessChessDO processChess = processChessService.getProcessChess(chessId);
        String hexId = processChess.getHexId();
        // 计算攻击距离
        int distance = HexagonUtil.distanceBetweenHexNums(hexId, targetHexId);
        if (distance != 1) {
            return CommonResult.error(CmdCodeEnums.ZS_CMD_ASSAULT.getOrder(), "超出攻击范围");
        }
        ChessEntityVO data = processChess.getData();
        if (data.getAssaultVal() == null || data.getAssaultVal() <= 0) {
            return CommonResult.error(CmdCodeEnums.ZS_CMD_ASSAULT.getOrder(), "无突击能力");
        }
        List<Long> chessIdList = param.getChessIdList();
        List<ProcessChessDO> chessList = processChessService.getProcessChessByIds(chessIdList);
        List<Hexagon> hexagons = HexagonUtil.getNeighborsHexagonNum(targetHexId, param.getMapId());
        Set<String> collect = hexagons.stream().map(Hexagon::getId).collect(Collectors.toSet());
        for (ProcessChessDO chessDO : chessList) {
            Integer deathStatus = chessDO.getDeathStatus();
            if (DeathStatusEnum.DEATH.getCode().equals(deathStatus)) {
                return CommonResult.error(CmdCodeEnums.ZS_CMD_ASSAULT.getOrder(), "联合攻击的棋子棋子存在已阵亡的棋子");
            }
            ChessEntityVO props = chessDO.getData();
            if (props.getAssaultVal() == null || props.getAssaultVal() <= 0) {
                return CommonResult.error(CmdCodeEnums.ZS_CMD_ASSAULT.getOrder(), "联合攻击的棋子存在无突击能力的棋子");
            }
            String chessHexId = chessDO.getHexId();
            if (!collect.contains(chessHexId)) {
                return CommonResult.error(CmdCodeEnums.ZS_CMD_ASSAULT.getOrder(), "联合攻击的棋子必须和目标相邻");
            }
        }
        param.setUuid(UUID.randomUUID().toString().replace("-", ""));
        super.deleteCommand(param);
        // 移除联合突击棋子的指令
        for (ProcessChessDO chessDO : chessList) {
            AssaultParamVO chessParam = new AssaultParamVO();
            chessParam.setProcessId(param.getProcessId());
            chessParam.setTaskId(chessDO.getId() + "");
            super.deleteCommand(chessParam);
        }
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(AssaultParamVO param) {
        super.addCommand(param);

        List<Long> chessIdList = param.getChessIdList();
        if (chessIdList != null && !chessIdList.isEmpty()) {
            List<ProcessChessDO> chessList = processChessService.getProcessChessByIds(chessIdList);
            for (ProcessChessDO chessDO : chessList) {
                AssaultParamVO paramVO = BeanUtils.toBean(param, AssaultParamVO.class);
                paramVO.setChessId(chessDO.getId());
                paramVO.setTaskId(chessDO.getId() + "");
                paramVO.setCmdCode(param.getCmdCode());
                super.addCommand(paramVO);
            }
        }
        return CommonResult.success();
    }

}
