package com.rq.satellite.module.bq.dal.mysql.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessPageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.enums.ProcessEndWayEnum;
import com.rq.satellite.module.bq.enums.ProcessStateEnum;
import org.apache.ibatis.annotations.Mapper;

/**
 * 推演进程 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface ProcessMapper extends BaseMapperX<ProcessDO> {

    default PageResult<ProcessDO> selectPage(ProcessPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessDO>()
                .eqIfPresent(ProcessDO::getScenarioId, reqVO.getScenarioId())
                .likeIfPresent(ProcessDO::getProcessName, reqVO.getProcessName())
                .eqIfPresent(ProcessDO::getProcessState, reqVO.getProcessState())
                .eqIfPresent(ProcessDO::getEndWay, reqVO.getEndWay())
                .eqIfPresent(ProcessDO::getProcessType, reqVO.getProcessType())
                .orderByDesc(ProcessDO::getId));
    }

    default int endProcess(Long processId, ProcessEndWayEnum endWay) {
        return updateById(new ProcessDO().setId(processId)
                .setProcessState(ProcessStateEnum.ENDING.getCode())
                .setEndWay(endWay.getCode())
        );
    }
}