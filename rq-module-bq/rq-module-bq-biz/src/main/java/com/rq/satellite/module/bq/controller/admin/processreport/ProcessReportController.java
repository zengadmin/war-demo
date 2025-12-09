package com.rq.satellite.module.bq.controller.admin.processreport;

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

import com.rq.satellite.module.bq.controller.admin.processreport.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processreport.ProcessReportDO;
import com.rq.satellite.module.bq.service.processreport.ProcessReportService;

@Tag(name = "管理后台 - 推演进程战报记录")
@RestController
@RequestMapping("/bq/process-report")
@Validated
public class ProcessReportController {

    @Resource
    private ProcessReportService processReportService;

    @PostMapping("/create")
    @Operation(summary = "创建推演进程战报记录")
    //@PreAuthorize("@ss.hasPermission('bq:process-report:create')")
    public CommonResult<Long> createProcessReport(@Valid @RequestBody ProcessReportSaveReqVO createReqVO) {
        return success(processReportService.createProcessReport(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新推演进程战报记录")
    @PreAuthorize("@ss.hasPermission('bq:process-report:update')")
    public CommonResult<Boolean> updateProcessReport(@Valid @RequestBody ProcessReportSaveReqVO updateReqVO) {
        processReportService.updateProcessReport(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除推演进程战报记录")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:process-report:delete')")
    public CommonResult<Boolean> deleteProcessReport(@RequestParam("id") Long id) {
        processReportService.deleteProcessReport(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得推演进程战报记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:process-report:query')")
    public CommonResult<ProcessReportRespVO> getProcessReport(@RequestParam("id") Long id) {
        ProcessReportDO processReport = processReportService.getProcessReport(id);
        return success(BeanUtils.toBean(processReport, ProcessReportRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得推演进程战报记录分页")
   // @PreAuthorize("@ss.hasPermission('bq:process-report:query')")
    public CommonResult<PageResult<ProcessReportRespVO>> getProcessReportPage(@Valid ProcessReportPageReqVO pageReqVO) {
        PageResult<ProcessReportDO> pageResult = processReportService.getProcessReportPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessReportRespVO.class));
    }


    @GetMapping("/getList")
    @Operation(summary = "获取战报记录")
   // @PreAuthorize("@ss.hasPermission('bq:process-report:query')")
    public CommonResult<List<ProcessReportRespVO>> getProcessReportList(@Valid ProcessReportRespVO respVO) {
        List<ProcessReportDO> list = processReportService.getProcessReportList(respVO);
        return success(BeanUtils.toBean(list, ProcessReportRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出推演进程战报记录 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:process-report:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessReportExcel(@Valid ProcessReportPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessReportDO> list = processReportService.getProcessReportPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "推演进程战报记录.xls", "数据", ProcessReportRespVO.class,
                        BeanUtils.toBean(list, ProcessReportRespVO.class));
    }

}