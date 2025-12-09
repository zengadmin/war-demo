package com.rq.satellite.module.bq.controller.admin.processreportstatistics;

import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import javax.validation.constraints.*;
import javax.validation.*;
import javax.servlet.http.*;
import java.util.*;
import java.io.IOException;

import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;

import static com.rq.satellite.framework.common.pojo.CommonResult.success;

import com.rq.satellite.framework.excel.core.util.ExcelUtils;

import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;

import static com.rq.satellite.framework.apilog.core.enums.OperateTypeEnum.*;

import com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processreportstatistics.ProcessReportStatisticsDO;
import com.rq.satellite.module.bq.service.processreportstatistics.ProcessReportStatisticsService;

@Tag(name = "管理后台 - 推演进程统计")
@RestController
@RequestMapping("/bq/process-report-statistics")
@Validated
public class ProcessReportStatisticsController {

    @Resource
    private ProcessReportStatisticsService processReportStatisticsService;


    @GetMapping("/get")
    @Operation(summary = "获得推演进程统计")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:process-report-statistics:query')")
    public CommonResult<ProcessReportStatisticsRespVO> getProcessReportStatistics(@RequestParam("id") Long id) {
        ProcessReportStatisticsDO processReportStatistics = processReportStatisticsService.getProcessReportStatistics(id);
        return success(BeanUtils.toBean(processReportStatistics, ProcessReportStatisticsRespVO.class));
    }


    @GetMapping("/getStatisticsData")
    @Operation(summary = "获得推演进程统计")
    public CommonResult<ReportStatisticsDataVO> getStatisticsData(@RequestParam("processId") Long processId, @RequestParam("mapType") String mapType) {

        return success(processReportStatisticsService.getStatisticsData(processId, mapType));
    }

    @GetMapping("/page")
    @Operation(summary = "获得推演进程统计分页")
    // @PreAuthorize("@ss.hasPermission('bq:process-report-statistics:query')")
    public CommonResult<PageResult<ProcessReportStatisticsRespVO>> getProcessReportStatisticsPage(@Valid ProcessReportStatisticsPageReqVO pageReqVO) {
        PageResult<ProcessReportStatisticsDO> pageResult = processReportStatisticsService.getProcessReportStatisticsPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessReportStatisticsRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出推演进程统计 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:process-report-statistics:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessReportStatisticsExcel(@Valid ProcessReportStatisticsPageReqVO pageReqVO,
                                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessReportStatisticsDO> list = processReportStatisticsService.getProcessReportStatisticsPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "推演进程统计.xls", "数据", ProcessReportStatisticsRespVO.class,
                BeanUtils.toBean(list, ProcessReportStatisticsRespVO.class));
    }

}