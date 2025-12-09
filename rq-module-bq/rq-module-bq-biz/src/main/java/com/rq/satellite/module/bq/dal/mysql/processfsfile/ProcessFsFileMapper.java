package com.rq.satellite.module.bq.dal.mysql.processfsfile;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFilePageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.processfsfile.ProcessFsFileDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 进程fs文件 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessFsFileMapper extends BaseMapperX<ProcessFsFileDO> {

    default PageResult<ProcessFsFileDO> selectPage(ProcessFsFilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessFsFileDO>()
                .eqIfPresent(ProcessFsFileDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessFsFileDO::getScenarioId, reqVO.getScenarioId())
                .eqIfPresent(ProcessFsFileDO::getMapType, reqVO.getMapType())
                .likeIfPresent(ProcessFsFileDO::getFileName, reqVO.getFileName())
                .eqIfPresent(ProcessFsFileDO::getHour, reqVO.getHour())
                .eqIfPresent(ProcessFsFileDO::getMinValue, reqVO.getMinValue())
                .eqIfPresent(ProcessFsFileDO::getMaxValue, reqVO.getMaxValue())
                .betweenIfPresent(ProcessFsFileDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProcessFsFileDO::getId));
    }

    default List<ProcessFsFileDO> selectIdAndHourAndMapTypeByProcessId(Long processId) {
        return selectList(new LambdaQueryWrapperX<ProcessFsFileDO>()
                .select(ProcessFsFileDO::getId, ProcessFsFileDO::getFileName,
                        ProcessFsFileDO::getHour,
                        ProcessFsFileDO::getMapType)
                .eq(ProcessFsFileDO::getProcessId, processId));
    }


    default List<ProcessFsFileDO> selectByProcessId(Long processId) {
        return selectList(new LambdaQueryWrapperX<ProcessFsFileDO>()
                .eq(ProcessFsFileDO::getProcessId, processId));
    }

    default Long selectIdByProcessIdAndMapTypeAndHour(Long processId,String mapType, Double hour) {
        ProcessFsFileDO fsFileDO = selectOne(new LambdaQueryWrapperX<ProcessFsFileDO>()
                .select(ProcessFsFileDO::getId)
                .eq(ProcessFsFileDO::getProcessId, processId)
                .eq(ProcessFsFileDO::getMapType, mapType)
                .eq(ProcessFsFileDO::getHour, hour));
        return fsFileDO == null ? null : fsFileDO.getId();
    }

    default ProcessFsFileDO selectByProcessIdAndMapTypeAndHour(Long processId,String mapType, Double hour) {
        return selectOne(new LambdaQueryWrapperX<ProcessFsFileDO>()
                .eq(ProcessFsFileDO::getProcessId, processId)
                .eq(ProcessFsFileDO::getMapType, mapType)
                .eq(ProcessFsFileDO::getHour, hour));
    }

    default Map<String,Double> selectDataByProcessIdAndMapTypeAndHour(Long processId, String mapType, Double hour) {
        ProcessFsFileDO fsFileDO = selectOne(new LambdaQueryWrapperX<ProcessFsFileDO>()
                .select(ProcessFsFileDO::getFsData)
                .eq(ProcessFsFileDO::getProcessId, processId)
                .eq(ProcessFsFileDO::getMapType, mapType)
                .eq(ProcessFsFileDO::getHour, hour));
        return fsFileDO == null ? null : fsFileDO.getFsData();
    }
}