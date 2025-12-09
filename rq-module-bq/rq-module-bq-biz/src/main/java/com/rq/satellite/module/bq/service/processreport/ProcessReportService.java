package com.rq.satellite.module.bq.service.processreport;

import java.util.*;
import javax.validation.*;
import com.rq.satellite.module.bq.controller.admin.processreport.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processreport.ProcessReportDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;

/**
 * 推演进程战报记录 Service 接口
 *
 * @author bq科技
 */
public interface ProcessReportService {

    /**
     * 创建推演进程战报记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessReport(@Valid ProcessReportSaveReqVO createReqVO);

    /**
     * 更新推演进程战报记录
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessReport(@Valid ProcessReportSaveReqVO updateReqVO);

    /**
     * 删除推演进程战报记录
     *
     * @param id 编号
     */
    void deleteProcessReport(Long id);

    /**
     * 获得推演进程战报记录
     *
     * @param id 编号
     * @return 推演进程战报记录
     */
    ProcessReportDO getProcessReport(Long id);

    /**
     * 获得推演进程战报记录分页
     *
     * @param pageReqVO 分页查询
     * @return 推演进程战报记录分页
     */
    PageResult<ProcessReportDO> getProcessReportPage(ProcessReportPageReqVO pageReqVO);

    List<ProcessReportDO> getProcessReportList(ProcessReportRespVO respVO);

}