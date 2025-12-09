package com.rq.satellite.module.bq.service.deduce.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.PathVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.path.AStarPathFindUtil;
import com.rq.satellite.module.bq.service.deduce.path.TerrainUtil;
import com.rq.satellite.module.bq.service.deduce.service.PathService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.process.ProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;

@Slf4j
@Service
public class PathServiceImpl implements PathService {

    @Resource
    private ProcessChessService processChessService;
    @Resource
    private ProcessService processService;

    @Override
    public PathVO findPath(MoveParamVO moveParamVO) {
        PathVO pathVO = new PathVO();
        List<String> endHexagonList = moveParamVO.getEndHexagonList();
        // endHexagonList 必须包含两个点，起点和终点
        if (ObjectUtil.isEmpty(endHexagonList) || endHexagonList.size() < 2) {
            throw exception(PATH_LENGTH_ERROR);
        }
        String deductionType = moveParamVO.getDeductionType();
        ProcessDO process = processService.getProcess(moveParamVO.getProcessId());
        Long mapId = null;
        if (deductionType.equals(DeductionTypeEnum.ZS.getCode())) {
            mapId = process.getZsMapId();
        } else {
            mapId = process.getZyMapId();
        }
        ChessEntityVO chessProps = processChessService.getChessProps(moveParamVO.getProcessId(), moveParamVO.getChessId());
        //  棋子类型
        String unitType = chessProps.getType();
        if (ChessSmallTypeEnums.isPersonal(unitType)) {
            unitType = "2";// 人员
        } else if (ChessSmallTypeEnums.isCar(unitType)) {
            unitType = "1"; //车辆
        } else if (ChessSmallTypeEnums.isUAV(unitType)) {
            unitType = "3"; //无人机
        } else if (ChessSmallTypeEnums.isHelicopter(unitType)) {
            unitType = "4"; //直升机
        } else {
            throw exception(UNKNOWN_CHESS_TYPE);
        }
        //  获取棋子机动力
        Integer chessMovePower = chessProps.getMotionForce();
        // 实际可到达的点
        Hexagon realyEndHexagon = null;
        List<Hexagon> hexagonList = new ArrayList<>();
        for (int i = 0; i < endHexagonList.size() - 1; i++) {
            String startHexagon = endHexagonList.get(i);
            String endHexagon = endHexagonList.get(i + 1);
            List<Hexagon> hexagonListTemp = AStarPathFindUtil.aStarPathFind(startHexagon, endHexagon, mapId, deductionType, Integer.parseInt(unitType));
            if(ObjectUtil.isNotEmpty(hexagonListTemp)){
                hexagonListTemp.remove(0);
                hexagonList.addAll(hexagonListTemp);
            }else{
                // 当前规划的点有不可以到达的地方，默认路径规划失败
                hexagonList = new ArrayList<>();
                break;
            }
        }

        // 处理机动力充足的情况 - 默认终点为路径的最后一个点
        if (ObjectUtil.isNotEmpty(hexagonList)) {
            realyEndHexagon = hexagonList.get(hexagonList.size() - 1);
            // 检查机动力是否足够走到每个点
            for (int i = 0; i < hexagonList.size(); i++) {
                Hexagon hexagon = hexagonList.get(i);
                int moveConsume = TerrainUtil.getMoveConsume(deductionType, hexagon.getTerrainCode(), Integer.parseInt(unitType));
                if (chessMovePower - moveConsume <= 0) {
                    // 机动力不足，设置实际可到达的点
                    realyEndHexagon = hexagon;
                    break;
                }
                chessMovePower -= moveConsume;
            }
        }
        pathVO.setRealyEndHexagon(realyEndHexagon);
        pathVO.setHexagonList(hexagonList);
        return pathVO;
    }


    @Override
    public List<String> findSimplePath(MoveParamVO moveParamVO) {
        List<String> path = moveParamVO.getEndHexagonList();
        if (CollUtil.isEmpty(path) || path.size() < 2){
            throw exception(PATH_LENGTH_ERROR);
        }
        String start = path.get(0);
        LinkedList<String> list = new LinkedList<>();
        if (path.size() == 2){
            String end = path.get(1);
            if (start.equals(end)){
                list.add(start);
                return list;
            }
        }
        list.add(start);
        for (int i = 1; i < path.size(); i++) {
            String end = path.get(i);
            List<Hexagon> hexagons = HexagonUtil.hexagonBetweenHexNums(start, end);
            for (Hexagon hexagon : hexagons) {
                if (!hexagon.getId().equals(start)){
                    list.add(hexagon.getId());
                }
            }
            start = end;
        }
        return list;
    }
}
