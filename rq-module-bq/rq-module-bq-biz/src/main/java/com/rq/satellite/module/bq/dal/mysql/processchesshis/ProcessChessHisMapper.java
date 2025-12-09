package com.rq.satellite.module.bq.dal.mysql.processchesshis;

import java.util.*;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.processchesshis.ProcessChessHisDO;
import org.apache.ibatis.annotations.Mapper;
import com.rq.satellite.module.bq.controller.admin.processchesshis.vo.*;

/**
 * 推演进程棋子表历史记录 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessChessHisMapper extends BaseMapperX<ProcessChessHisDO> {

    default PageResult<ProcessChessHisDO> selectPage(ProcessChessHisPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessChessHisDO>()
                .eqIfPresent(ProcessChessHisDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessChessHisDO::getProcessSeatId, reqVO.getProcessSeatId())
                .eqIfPresent(ProcessChessHisDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ProcessChessHisDO::getCampCode, reqVO.getCampCode())
                .eqIfPresent(ProcessChessHisDO::getRoundId, reqVO.getRoundId())
                .eqIfPresent(ProcessChessHisDO::getChessType, reqVO.getChessType())
                .eqIfPresent(ProcessChessHisDO::getData, reqVO.getData())
                .likeIfPresent(ProcessChessHisDO::getChessName, reqVO.getChessName())
                .eqIfPresent(ProcessChessHisDO::getLon, reqVO.getLon())
                .eqIfPresent(ProcessChessHisDO::getLat, reqVO.getLat())
                .eqIfPresent(ProcessChessHisDO::getLv, reqVO.getLv())
                .eqIfPresent(ProcessChessHisDO::getZ, reqVO.getZ())
                .eqIfPresent(ProcessChessHisDO::getIsDeploy, reqVO.getIsDeploy())
                .eqIfPresent(ProcessChessHisDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ProcessChessHisDO::getSpecialStatus, reqVO.getSpecialStatus())
                .eqIfPresent(ProcessChessHisDO::getDeathStatus, reqVO.getDeathStatus())
                .eqIfPresent(ProcessChessHisDO::getHexId, reqVO.getHexId())
                .eqIfPresent(ProcessChessHisDO::getHexData, reqVO.getHexData())
                .eqIfPresent(ProcessChessHisDO::getPicUrl, reqVO.getPicUrl())
                .eqIfPresent(ProcessChessHisDO::getRangeRoundNumber, reqVO.getRangeRoundNumber())
                .eqIfPresent(ProcessChessHisDO::getBombingRoundNumber, reqVO.getBombingRoundNumber())
                .betweenIfPresent(ProcessChessHisDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProcessChessHisDO::getId));
    }

    default List<ProcessChessHisDO> selectList(ProcessChessHisRespVO respVO) {
        return selectList( new LambdaQueryWrapperX<ProcessChessHisDO>()
                .eqIfPresent(ProcessChessHisDO::getProcessId, respVO.getProcessId())
                .eqIfPresent(ProcessChessHisDO::getProcessSeatId, respVO.getProcessSeatId())
                .eqIfPresent(ProcessChessHisDO::getMapType, respVO.getMapType())
                .eqIfPresent(ProcessChessHisDO::getCampCode, respVO.getCampCode())
                .eqIfPresent(ProcessChessHisDO::getRoundId, respVO.getRoundId())
                .eqIfPresent(ProcessChessHisDO::getChessType, respVO.getChessType())
                .eqIfPresent(ProcessChessHisDO::getData, respVO.getData())
                .likeIfPresent(ProcessChessHisDO::getChessName, respVO.getChessName())
                .eqIfPresent(ProcessChessHisDO::getLon, respVO.getLon())
                .eqIfPresent(ProcessChessHisDO::getLat, respVO.getLat())
                .eqIfPresent(ProcessChessHisDO::getLv, respVO.getLv())
                .eqIfPresent(ProcessChessHisDO::getZ, respVO.getZ())
                .eqIfPresent(ProcessChessHisDO::getIsDeploy, respVO.getIsDeploy())
                .eqIfPresent(ProcessChessHisDO::getStatus, respVO.getStatus())
                .eqIfPresent(ProcessChessHisDO::getSpecialStatus, respVO.getSpecialStatus())
                .eqIfPresent(ProcessChessHisDO::getDeathStatus, respVO.getDeathStatus())
                .eqIfPresent(ProcessChessHisDO::getHexId, respVO.getHexId())
                .eqIfPresent(ProcessChessHisDO::getHexData, respVO.getHexData())
                .eqIfPresent(ProcessChessHisDO::getPicUrl, respVO.getPicUrl())
                .eqIfPresent(ProcessChessHisDO::getRangeRoundNumber, respVO.getRangeRoundNumber())
                .eqIfPresent(ProcessChessHisDO::getBombingRoundNumber, respVO.getBombingRoundNumber())
                .orderByDesc(ProcessChessHisDO::getId));
    }

}