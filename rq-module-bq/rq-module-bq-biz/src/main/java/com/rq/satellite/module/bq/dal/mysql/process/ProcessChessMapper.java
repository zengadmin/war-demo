package com.rq.satellite.module.bq.dal.mysql.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 推演进程棋子 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessChessMapper extends BaseMapperX<ProcessChessDO> {

    default PageResult<ProcessChessDO> selectPage(ProcessChessPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessChessDO>()
                .eqIfPresent(ProcessChessDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessChessDO::getCampCode, reqVO.getCampCode())
                .eqIfPresent(ProcessChessDO::getCountryId, reqVO.getCountryId())
                .eqIfPresent(ProcessChessDO::getProcessSeatId, reqVO.getProcessSeatId())
                .eqIfPresent(ProcessChessDO::getChessId, reqVO.getChessId())
                .eqIfPresent(ProcessChessDO::getChessTemplateId, reqVO.getChessTemplateId())
                .likeIfPresent(ProcessChessDO::getChessName, reqVO.getChessName())
                .eqIfPresent(ProcessChessDO::getUnitType, reqVO.getUnitType())
                .eqIfPresent(ProcessChessDO::getParentId, reqVO.getParentId())
                .eqIfPresent(ProcessChessDO::getSort, reqVO.getSort())
                .eqIfPresent(ProcessChessDO::getLv, reqVO.getLv())
                .eqIfPresent(ProcessChessDO::getLon, reqVO.getLon())
                .eqIfPresent(ProcessChessDO::getLat, reqVO.getLat())
                .eqIfPresent(ProcessChessDO::getZ, reqVO.getZ())
                .eqIfPresent(ProcessChessDO::getIsDeploy, reqVO.getIsDeploy())
                .eqIfPresent(ProcessChessDO::getSource, reqVO.getSource())
                .eqIfPresent(ProcessChessDO::getCommandIds, reqVO.getCommandIds())
                .eqIfPresent(ProcessChessDO::getChessType, reqVO.getChessType())
                .eqIfPresent(ProcessChessDO::getData, reqVO.getData())
                .eqIfPresent(ProcessChessDO::getOpId, reqVO.getOpId())
                .eqIfPresent(ProcessChessDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ProcessChessDO::getFightType, reqVO.getFightType())
                .eqIfPresent(ProcessChessDO::getHexId, reqVO.getHexId())
                .eqIfPresent(ProcessChessDO::getPicUrl, reqVO.getPicUrl())
                .orderByDesc(ProcessChessDO::getId));
    }

    default List<ProcessChessDO> selectList(ProcessChessSaveReqVO processChessSaveReqVO) {
        return selectList(new LambdaQueryWrapperX<ProcessChessDO>()
                .eqIfPresent(ProcessChessDO::getProcessId, processChessSaveReqVO.getProcessId())
                .eqIfPresent(ProcessChessDO::getCampCode, processChessSaveReqVO.getCampCode())
                .eqIfPresent(ProcessChessDO::getHexId, processChessSaveReqVO.getHexId())
                .eqIfPresent(ProcessChessDO::getMapType, processChessSaveReqVO.getMapType())
                .eqIfPresent(ProcessChessDO::getProcessSeatId, processChessSaveReqVO.getProcessSeatId())
                .eqIfPresent(ProcessChessDO::getDeathStatus, processChessSaveReqVO.getDeathStatus())
        );
    }

    /**
     * 查询想定已部署的棋子图上棋子
     *
     * @param scenarioId
     * @param scenarioSeatId
     * @return:
     */
    List<ProcessChessDO> selectProcessChessByScenarioIdAndScenarioSeatId(@Param("scenarioId") Long scenarioId, @Param("scenarioSeatId") Long scenarioSeatId);

    /**
     * 查询想定配置的图外棋子
     *
     * @param scenarioId
     * @param scenarioSeatId
     * @return:
     */
    List<ProcessChessDO> selectProcessOutChessByScenarioIdAndScenarioSeatId(@Param("scenarioId") Long scenarioId, @Param("scenarioSeatId") Long scenarioSeatId);

    default ProcessChessDO selectByProcessIdAndId(Long processId, Long chessId) {
        return selectOne(new LambdaQueryWrapperX<ProcessChessDO>()
                .eq(ProcessChessDO::getProcessId, processId)
                .eq(ProcessChessDO::getId, chessId));
    }

    default List<ProcessChessDO> getProcessChessByIds(List<Long> chessIdList) {
        return selectList(new LambdaQueryWrapperX<ProcessChessDO>()
                .in(ProcessChessDO::getId, chessIdList));
    }

    default List<ProcessChessDO> getAliveProcessChessByIds(List<Long> chessIdList){
        return selectList(new LambdaQueryWrapperX<ProcessChessDO>()
                .in(ProcessChessDO::getId, chessIdList)
                .eq(ProcessChessDO::getDeathStatus, DeathStatusEnum.ALIVE.getCode()));
    }


    default void updateProcessChessStatus(Long processId, String mapType) {
        update(new ProcessChessDO().setStatus(ChessStatusEnums.NO_ACTION.getCode()),
                new LambdaQueryWrapperX<ProcessChessDO>()
                        .eq(ProcessChessDO::getProcessId, processId)
                        .eq(ProcessChessDO::getMapType, mapType));
    }

    default void updateChessStatus(Long processId, Long id, String code) {
        update(new ProcessChessDO().setStatus(code),
                new LambdaQueryWrapperX<ProcessChessDO>()
                        .eq(ProcessChessDO::getProcessId, processId)
                        .eq(ProcessChessDO::getId, id));
    }

    default List<ProcessChessDO> getAliveChessByHexagon(Long processId, String campCode, String mapType,
                                                        List<String> hexIdList) {
        return selectList(new LambdaQueryWrapperX<ProcessChessDO>()
                .eq(ProcessChessDO::getProcessId, processId)
                .eq(ProcessChessDO::getCampCode, campCode)
                .eq(ProcessChessDO::getMapType, mapType)
                .eq(ProcessChessDO::getDeathStatus, DeathStatusEnum.ALIVE.getCode())
                .in(ProcessChessDO::getHexId, hexIdList)
        );
    }

    void updateAllChessMoraleLevel(@Param("processId") Long processId, @Param("moraleLevel") int moraleLevel);
}