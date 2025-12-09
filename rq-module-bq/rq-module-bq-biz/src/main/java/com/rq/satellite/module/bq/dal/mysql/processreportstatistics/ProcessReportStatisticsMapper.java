package com.rq.satellite.module.bq.dal.mysql.processreportstatistics;

import java.util.*;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.processreportstatistics.ProcessReportStatisticsDO;
import org.apache.ibatis.annotations.Mapper;
import com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo.*;
import org.apache.ibatis.annotations.Param;

/**
 * 推演进程统计 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessReportStatisticsMapper extends BaseMapperX<ProcessReportStatisticsDO> {

    default PageResult<ProcessReportStatisticsDO> selectPage(ProcessReportStatisticsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessReportStatisticsDO>()
                .eqIfPresent(ProcessReportStatisticsDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessReportStatisticsDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ProcessReportStatisticsDO::getCampCode, reqVO.getCampCode())
                .eqIfPresent(ProcessReportStatisticsDO::getRoundId, reqVO.getRoundId())
                .eqIfPresent(ProcessReportStatisticsDO::getCmdCode, reqVO.getCmdCode())
                .eqIfPresent(ProcessReportStatisticsDO::getProcessChessId, reqVO.getProcessChessId())
                .eqIfPresent(ProcessReportStatisticsDO::getTargetProcessChessId, reqVO.getTargetProcessChessId())
                .eqIfPresent(ProcessReportStatisticsDO::getLossLevel, reqVO.getLossLevel())
                .eqIfPresent(ProcessReportStatisticsDO::getDeathStatus, reqVO.getDeathStatus())
                .eqIfPresent(ProcessReportStatisticsDO::getData, reqVO.getData())
                .betweenIfPresent(ProcessReportStatisticsDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProcessReportStatisticsDO::getId));
    }

    List<ReportStatisticsVO> getDamagedData(@Param("processId") Long processId
            , @Param("mapType") String mapType
            , @Param("campCode") String campCode
            , @Param("roundNum") int roundNum
    );

    List<ReportStatisticsVO> getDeathData(@Param("processId") Long processId
            , @Param("mapType") String mapType
            , @Param("campCode") String campCode
            , @Param("roundNum") int roundNum
    );

    List<ReportStatisticsVO> getIntactData(@Param("processId") Long processId
            , @Param("mapType") String mapType
            , @Param("campCode") String campCode
            , @Param("roundNum") int roundNum
    );

    List<ReportStatisticsVO> getComprehensiveData(@Param("processId") Long processId
            , @Param("mapType") String mapType
            , @Param("campCode") String campCode
    );
}