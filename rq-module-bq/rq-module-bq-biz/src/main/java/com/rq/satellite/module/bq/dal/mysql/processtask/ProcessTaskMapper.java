package com.rq.satellite.module.bq.dal.mysql.processtask;

import java.util.*;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.processtask.ProcessTaskDO;
import org.apache.ibatis.annotations.Mapper;
import com.rq.satellite.module.bq.controller.admin.processtask.vo.*;

/**
 * 推演进程命令任务 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessTaskMapper extends BaseMapperX<ProcessTaskDO> {

    default PageResult<ProcessTaskDO> selectPage(ProcessTaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessTaskDO>()
                .eqIfPresent(ProcessTaskDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessTaskDO::getCmdCode, reqVO.getCmdCode())
                .eqIfPresent(ProcessTaskDO::getProcessChessId, reqVO.getProcessChessId())
                .eqIfPresent(ProcessTaskDO::getCampCode, reqVO.getCampCode())
                .likeIfPresent(ProcessTaskDO::getChessName, reqVO.getChessName())
                .eqIfPresent(ProcessTaskDO::getCmdState, reqVO.getCmdState())
                .eqIfPresent(ProcessTaskDO::getData, reqVO.getData())
                .eqIfPresent(ProcessTaskDO::getTargetChessId, reqVO.getTargetChessId())
                .eqIfPresent(ProcessTaskDO::getTargetHexId, reqVO.getTargetHexId())
                .eqIfPresent(ProcessTaskDO::getProcessStrategy, reqVO.getProcessStrategy())
                .eqIfPresent(ProcessTaskDO::getEstimateData, reqVO.getEstimateData())
                .eqIfPresent(ProcessTaskDO::getTaskType, reqVO.getTaskType())
                .orderByDesc(ProcessTaskDO::getId));
    }

}