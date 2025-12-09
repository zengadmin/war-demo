package com.rq.satellite.module.bq.service.processreportstatistics;

import java.util.*;
import javax.validation.*;

import com.rq.satellite.module.bq.controller.admin.command.vo.*;
import com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.processreportstatistics.ProcessReportStatisticsDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;

/**
 * 推演进程统计 Service 接口
 *
 * @author bq科技
 */
public interface ProcessReportStatisticsService {

    /**
     * 创建推演进程统计
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessReportStatistics(@Valid ProcessReportStatisticsSaveReqVO createReqVO);

    /**
     * 更新推演进程统计
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessReportStatistics(@Valid ProcessReportStatisticsSaveReqVO updateReqVO);

    /**
     * 删除推演进程统计
     *
     * @param id 编号
     */
    void deleteProcessReportStatistics(Long id);

    /**
     * 获得推演进程统计
     *
     * @param id 编号
     * @return 推演进程统计
     */
    ProcessReportStatisticsDO getProcessReportStatistics(Long id);

    ReportStatisticsDataVO getStatisticsData(Long processId,String mapType);

    /**
     * 获得推演进程统计分页
     *
     * @param pageReqVO 分页查询
     * @return 推演进程统计分页
     */
    PageResult<ProcessReportStatisticsDO> getProcessReportStatisticsPage(ProcessReportStatisticsPageReqVO pageReqVO);


    void addStatistics(LightWeaponParamVO param, ProcessChessDO target);

    void addStatistics(ArtilleryParamVO param);

    void addStatistics(BombingParamVO param);

    void addStatistics(DirectFireParamVO param, ProcessChessDO attacker, ProcessChessDO defenderChess);

    void addStatistics(IndirectFireParamVO param, ProcessChessDO attacker, ProcessChessDO defenderChess);

    void addStatistics(LongRangeArtilleryParamVO param);
}