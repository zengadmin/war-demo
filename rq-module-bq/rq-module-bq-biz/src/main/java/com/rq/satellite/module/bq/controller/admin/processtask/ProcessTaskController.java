package com.rq.satellite.module.bq.controller.admin.processtask;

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

import com.rq.satellite.module.bq.controller.admin.processtask.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processtask.ProcessTaskDO;
import com.rq.satellite.module.bq.service.processtask.ProcessTaskService;

@Tag(name = "管理后台 - 推演进程命令任务")
@RestController
@RequestMapping("/bq/process-task")
@Validated
public class ProcessTaskController {

    @Resource
    private ProcessTaskService processTaskService;

    @PostMapping("/create")
    @Operation(summary = "创建推演进程命令任务")
    //@PreAuthorize("@ss.hasPermission('bq:process-task:create')")
    public CommonResult<Long> createProcessTask(@Valid @RequestBody ProcessTaskSaveReqVO createReqVO) {
        return success(processTaskService.createProcessTask(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新推演进程命令任务")
    @PreAuthorize("@ss.hasPermission('bq:process-task:update')")
    public CommonResult<Boolean> updateProcessTask(@Valid @RequestBody ProcessTaskSaveReqVO updateReqVO) {
        processTaskService.updateProcessTask(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除推演进程命令任务")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:process-task:delete')")
    public CommonResult<Boolean> deleteProcessTask(@RequestParam("id") Long id) {
        processTaskService.deleteProcessTask(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得推演进程命令任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:process-task:query')")
    public CommonResult<ProcessTaskRespVO> getProcessTask(@RequestParam("id") Long id) {
        ProcessTaskDO processTask = processTaskService.getProcessTask(id);
        return success(BeanUtils.toBean(processTask, ProcessTaskRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得推演进程命令任务分页")
   // @PreAuthorize("@ss.hasPermission('bq:process-task:query')")
    public CommonResult<PageResult<ProcessTaskRespVO>> getProcessTaskPage(@Valid ProcessTaskPageReqVO pageReqVO) {
        PageResult<ProcessTaskDO> pageResult = processTaskService.getProcessTaskPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessTaskRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出推演进程命令任务 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:process-task:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessTaskExcel(@Valid ProcessTaskPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessTaskDO> list = processTaskService.getProcessTaskPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "推演进程命令任务.xls", "数据", ProcessTaskRespVO.class,
                        BeanUtils.toBean(list, ProcessTaskRespVO.class));
    }

}