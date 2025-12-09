package com.rq.satellite.module.bq.service.deduce.handler.zs.move;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.LightWeaponParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.MoveEffectDTO;
import com.rq.satellite.module.bq.service.deduce.effect.MoveWeaponDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.service.deduce.handler.zs.attack.LightWeaponCmdHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.FirePowerService;
import com.rq.satellite.module.bq.service.deduce.service.WeaponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.ENGINE_MOVE_COMMAND_POWER_ERROR;


@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_MOVE)
public class MoveCmdHandler extends AbstractBusinessHandler<MoveParamVO> {

    @Resource
    private WeaponService weaponService;
    @Resource
    private FirePowerService firePowerService;
    @Resource
    private LightWeaponCmdHandler lightWeaponCmdHandler;

    @Override
    public void executeCommand(MoveParamVO param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        List<ProcessChessDO> enemyChess = super.getEnemyChess(param, processChess, null);
        // 获取地敌方的埋伏单位棋子
        enemyChess = enemyChess.stream().filter(processChessDO -> processChessDO.getStatus().equals(ChessStatusEnums.AMBUSH.getCode())).collect(Collectors.toList());
        LinkedList<String> movePath = new LinkedList<>();
        LinkedList<String> path = param.getPath();
        List<MoveWeaponDTO> moveWeaponDTOList = new ArrayList<>();
        for (int i = 0; i < path.size(); i++) {
            String currentHexagon = path.get(i);
            //同格敌方棋子检查
            List<ProcessChessDO> enemySameHexChess = super.getEnemyChess(param, processChess, currentHexagon);
            if (ObjectUtil.isNotEmpty(enemySameHexChess)) {
                return;
            }
            if (ObjectUtil.isNotEmpty(enemyChess)) {
                ProcessChessDO buriedChess = getBuriedChess(param, enemyChess, currentHexagon);
                if (ObjectUtil.isNotEmpty(buriedChess)) {
                    // 删除埋伏棋子
                    Iterator<ProcessChessDO> iterator = enemyChess.iterator();
                    while (iterator.hasNext()) {
                        if (iterator.next() == buriedChess) {
                            iterator.remove();
                            break;
                        }
                    }
                    // 执行轻武器攻击
                    executeLightWeaponFire(param, processChess, buriedChess);
                    MoveWeaponDTO moveWeaponDTO = new MoveWeaponDTO();
                    moveWeaponDTO.setTargetChessId(buriedChess.getId());
                    moveWeaponDTO.setTargetHexagon(buriedChess.getHexId());
                    moveWeaponDTO.setCurrentHexagon(currentHexagon);
                    moveWeaponDTOList.add(moveWeaponDTO);
                    processChess = processChessService.getProcessChess(param.getChessId());
                    movePath.add(currentHexagon);
                    // 更新埋伏的棋子状态为未行动
                    processChessService.updateChessStatus(buriedChess.getProcessId(), buriedChess.getId(), ChessStatusEnums.NO_ACTION.getCode());
                    if (processChess != null && DeathStatusEnum.DEATH.getCode().equals(processChess.getDeathStatus())) {
                        param.setDieFlag(Boolean.TRUE);
                        return;
                    }
                }
            }
            // 相邻检查
            List<Hexagon> neighborsHexagonNum = HexagonUtil.getNeighborsHexagonNum(currentHexagon, param.getMapId());
            boolean hasEnemy = false;
            for (Hexagon neighborHexagonNum : neighborsHexagonNum) {
                List<ProcessChessDO> enemyProcessChessDOSList = getEnemyChess(param, processChess, neighborHexagonNum.getId());
                if (ObjectUtil.isNotEmpty(enemyProcessChessDOSList)) {
                    hasEnemy = true;
                    break; // 发现敌方棋子即停止
                }
            }
            movePath.add(currentHexagon);
            if (hasEnemy) {
                break;
            }
        }
        // 机动路径
        param.setMovePath(movePath);
        // 机动遇到的敌方埋伏单位
        param.setMoveWeaponDTOList(moveWeaponDTOList);
    }


    /**
     * 轻武器射击
     *
     * @param moveParamVO
     * @param processChess
     * @param buriedEnemyChess
     * @return processChess是否被消灭
     */
    public void executeLightWeaponFire(MoveParamVO moveParamVO, ProcessChessDO processChess, ProcessChessDO buriedEnemyChess) {
        LightWeaponParamVO param = BeanUtils.toBean(moveParamVO, LightWeaponParamVO.class);
        param.setTargetChessId(processChess.getId());
        param.setChessId(buriedEnemyChess.getId());
//        ChessEntityVO attackerProps = processChessService.getChessProps(param.getProcessId(), buriedEnemyChess.getId());
        // 1. 获取射距
//        int distance = HexagonUtil.distanceBetweenHexNums(processChess.getHexId(), buriedEnemyChess.getHexId());
//        Integer lightBaseFirepower = firePowerService.getLightBaseFirepower(attackerProps, distance);
        lightWeaponCmdHandler.executeCommand(param);
        lightWeaponCmdHandler.commandResult(param);
//        weaponService.executeWeaponCmd(param, lightBaseFirepower);
    }

    private ProcessChessDO getBuriedChess(MoveParamVO moveParamVO, List<ProcessChessDO> enemyProcessChessDOSList, String hexagonNum) {
        // 取出一个符合埋伏的单位棋子 是否满足轻武器射击条件  通视和射程判断
        for (ProcessChessDO enemyProcessChessDO : enemyProcessChessDOSList) {
            // 同视判断
            Boolean linedOfSight = lineOfSight(enemyProcessChessDO.getHexId(), hexagonNum, moveParamVO);
            if (linedOfSight) {
                ChessEntityVO attackerProps = processChessService.getChessProps(moveParamVO.getProcessId(), enemyProcessChessDO.getId());
                Integer lightWeaponShootRange = attackerProps.getLightWeaponShootRange();
                // 获取射距
                int distance = HexagonUtil.distanceBetweenHexNums(enemyProcessChessDO.getHexId(), hexagonNum);
                if (lightWeaponShootRange > distance) {
                    return enemyProcessChessDO;
                }
            }
        }
        return null;
    }


    @Override
    public void commandResult(MoveParamVO param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        if (ObjectUtil.isNotEmpty(param.getMovePath())) {
            // 机动过程种遇到埋伏棋子执行的轻武器射击效果处理
            List<MoveWeaponDTO> moveWeaponDTOList = param.getMoveWeaponDTOList();
            pushMoveEffect(param, moveWeaponDTOList);
            String beforeHexId = processChess.getHexId();
            processChess.setHexId(param.getMovePath().getLast());
            // 设置为机动状态
            processChess.setStatus(ChessStatusEnums.MOVE.getCode());
            String report = String.format("棋子%s从%s机动到%s", processChess.getChessName(), beforeHexId, param.getMovePath().getLast());
            super.addReport(param, processChess, report);
        }
        // param.getDieFlag()可能为null
        if (Boolean.TRUE.equals(param.getDieFlag())) {
            processChess.setDeathStatus(1);
            super.handlerChessDie(param, processChess);
        }
        processChessService.updateProcessChessData(processChess);
    }

    @Override
    protected CommonResult cmdValidate(MoveParamVO param) {
        // 获取棋子机动力
        ChessEntityVO chessProps = processChessService.getChessProps(param.getProcessId(), param.getChessId());
        int movePower = chessProps.getMotionForce();
        if (movePower < 0) {
            return CommonResult.error(ENGINE_MOVE_COMMAND_POWER_ERROR);
        }
        // TODO  突击指令的判断
        // 删除原来的指令
        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(MoveParamVO param) {
        super.addCommand(param);
        return CommonResult.success();
    }

    private void pushMoveEffect(MoveParamVO param, List<MoveWeaponDTO> moveWeaponDTOList) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(param.getCampCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        MoveEffectDTO moveEffectDTO = new MoveEffectDTO();
        moveEffectDTO.setMovePath(param.getMovePath());
        moveEffectDTO.setMoveWeaponDTOList(moveWeaponDTOList);
        moveEffectDTO.setChessId(param.getChessId());
        moveEffectDTO.setEndHexagonList(param.getEndHexagonList());
        pushDTO.setPushData(moveEffectDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.MOVE_EFFECT.getCode());
        pushService.pushData(pushDTO);
    }
}
