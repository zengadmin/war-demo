package com.rq.satellite.module.bq.service.deduce.handler.zy.move;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.CampEnum;
import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.enums.WebsocketCodeEnum;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.MoveEffectDTO;
import com.rq.satellite.module.bq.service.deduce.effect.MoveWeaponDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.ENGINE_MOVE_COMMAND_POWER_ERROR;


@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZY_CMD_MOVE)
public class ZyMoveCmdHandler extends AbstractBusinessHandler<MoveParamVO> {

    @Override
    public void executeCommand(MoveParamVO param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        LinkedList<String> movePath = new LinkedList<>();
        LinkedList<String> path = param.getPath();
        for (int i = 0; i < path.size(); i++) {
            String currentHexagon = path.get(i);
            //同格敌方棋子检查
            List<ProcessChessDO> enemySameHexChess = super.getEnemyChess(param, processChess, currentHexagon);
            if (ObjectUtil.isNotEmpty(enemySameHexChess)) {
                return;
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
    }



    @Override
    public void commandResult(MoveParamVO param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        if (ObjectUtil.isNotEmpty(param.getMovePath())) {
            List<MoveWeaponDTO> moveWeaponDTOList = param.getMoveWeaponDTOList();
            pushMoveEffect(param, moveWeaponDTOList);
            String beforeHexId = processChess.getHexId();
            processChess.setHexId(param.getMovePath().getLast());
            // 设置为机动状态
            processChess.setStatus(ChessStatusEnums.MOVE.getCode());
            String report = String.format("棋子%s从%s机动到%s", processChess.getChessName(), beforeHexId, param.getMovePath().getLast());
            super.addReport(param, processChess, report);
            processChessService.updateProcessChessData(processChess);
        }
    }

    @Override
    protected CommonResult cmdValidate(MoveParamVO param) {
        // 获取棋子机动力
        ChessEntityVO chessProps = processChessService.getChessProps(param.getProcessId(), param.getChessId());
        int movePower = chessProps.getMotionForce();
        if (movePower < 0) {
            return CommonResult.error(ENGINE_MOVE_COMMAND_POWER_ERROR);
        }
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
