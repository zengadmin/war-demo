package com.rq.satellite.module.bq.dal.mysql.process;

import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessSeatChessDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 进程席位可控棋子 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessSeatChessMapper extends BaseMapperX<ProcessSeatChessDO> {

//    default PageResult<ProcessSeatChessDO> selectPage(ProcessSeatChessPageReqVO reqVO) {
//        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessSeatChessDO>()
//                .eqIfPresent(ProcessSeatChessDO::getSeatId, reqVO.getSeatId())
//                .eqIfPresent(ProcessSeatChessDO::getProcessId, reqVO.getProcessId())
//                .eqIfPresent(ProcessSeatChessDO::getProcessChessId, reqVO.getProcessChessId())
//                .eqIfPresent(ProcessSeatChessDO::getOpId, reqVO.getOpId())
//                .eqIfPresent(ProcessSeatChessDO::getStatus, reqVO.getStatus())
//                .orderByDesc(ProcessSeatChessDO::getId));
//    }

}