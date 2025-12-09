package com.rq.satellite.module.bq.dal.mysql.processreport;

import java.util.*;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.processreport.ProcessReportDO;
import org.apache.ibatis.annotations.Mapper;
import com.rq.satellite.module.bq.controller.admin.processreport.vo.*;

/**
 * 推演进程战报记录 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ProcessReportMapper extends BaseMapperX<ProcessReportDO> {

    default PageResult<ProcessReportDO> selectPage(ProcessReportPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ProcessReportDO>()
                .eqIfPresent(ProcessReportDO::getProcessId, reqVO.getProcessId())
                .eqIfPresent(ProcessReportDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ProcessReportDO::getCampCode, reqVO.getCampCode())
                .eqIfPresent(ProcessReportDO::getRoundId, reqVO.getRoundId())
                .eqIfPresent(ProcessReportDO::getChessId, reqVO.getChessId())
                .likeIfPresent(ProcessReportDO::getChessName, reqVO.getChessName())
                .eqIfPresent(ProcessReportDO::getAttachmentUrl, reqVO.getAttachmentUrl())
                .eqIfPresent(ProcessReportDO::getCmdCode, reqVO.getCmdCode())
                .eqIfPresent(ProcessReportDO::getData, reqVO.getData())
                .eqIfPresent(ProcessReportDO::getReportResult, reqVO.getReportResult())
                .betweenIfPresent(ProcessReportDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ProcessReportDO::getId));
    }

    default List<ProcessReportDO> selectList(ProcessReportRespVO respVO) {
        return selectList(new LambdaQueryWrapperX<ProcessReportDO>()
                .eqIfPresent(ProcessReportDO::getProcessId, respVO.getProcessId())
                .eqIfPresent(ProcessReportDO::getMapType, respVO.getMapType())
                .eqIfPresent(ProcessReportDO::getCampCode, respVO.getCampCode())
                .eqIfPresent(ProcessReportDO::getRoundId, respVO.getRoundId())
                .eqIfPresent(ProcessReportDO::getChessId, respVO.getChessId())
                .likeIfPresent(ProcessReportDO::getChessName, respVO.getChessName())
                .eqIfPresent(ProcessReportDO::getAttachmentUrl, respVO.getAttachmentUrl())
                .eqIfPresent(ProcessReportDO::getCmdCode, respVO.getCmdCode())
                .eqIfPresent(ProcessReportDO::getData, respVO.getData())
                .eqIfPresent(ProcessReportDO::getReportResult, respVO.getReportResult())
                .orderByDesc(ProcessReportDO::getId));
    }

}