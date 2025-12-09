package com.rq.satellite.module.bq.dal.mysql.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatPageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessSeatDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 推演进程席位 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessSeatMapper extends BaseMapperX<ProcessSeatDO> {

    default PageResult<ProcessSeatDO> selectPage(ProcessSeatPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessSeatDO>()
                .likeIfPresent(ProcessSeatDO::getSeatName, reqVO.getSeatName())
                .eqIfPresent(ProcessSeatDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessSeatDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ProcessSeatDO::getUserId, reqVO.getUserId())
                .eqIfPresent(ProcessSeatDO::getCountryId, reqVO.getCountryId())
                .eqIfPresent(ProcessSeatDO::getCampCode, reqVO.getCampCode())
                .eqIfPresent(ProcessSeatDO::getSeatPassword, reqVO.getSeatPassword())
                .eqIfPresent(ProcessSeatDO::getIsPlan, reqVO.getIsPlan())
                .eqIfPresent(ProcessSeatDO::getSeatRole, reqVO.getSeatRole())
                .eqIfPresent(ProcessSeatDO::getSeatPower, reqVO.getSeatPower())
                .eqIfPresent(ProcessSeatDO::getSeatState, reqVO.getSeatState())
                .eqIfPresent(ProcessSeatDO::getOpId, reqVO.getOpId())
                .eqIfPresent(ProcessSeatDO::getStatus, reqVO.getStatus())
                .orderByDesc(ProcessSeatDO::getId));
    }

    default List<ProcessSeatDO> selectList(ProcessSeatPageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<ProcessSeatDO>()
                .likeIfPresent(ProcessSeatDO::getSeatName, reqVO.getSeatName())
                .eqIfPresent(ProcessSeatDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessSeatDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ProcessSeatDO::getCampCode, reqVO.getCampCode())
                .inIfPresent(ProcessSeatDO::getCampCode, reqVO.getCampCodeList())
                .eqIfPresent(ProcessSeatDO::getUserId, reqVO.getUserId())
        );
    }

    default List<ProcessSeatDO> selectListByProcessId(Long processId) {
        return selectList(new LambdaQueryWrapperX<ProcessSeatDO>()
                .eq(ProcessSeatDO::getProcessId, processId));
    }

    default Long selectUserNullByProcessId(Long processId) {
        return selectCount(new LambdaQueryWrapperX<ProcessSeatDO>()
                .isNull(ProcessSeatDO::getUserId)
                .eq(ProcessSeatDO::getProcessId, processId));
    }
}