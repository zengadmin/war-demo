package com.rq.satellite.module.bq.controller.admin.process;

import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.excel.core.util.ExcelUtils;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.service.process.ProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static com.rq.satellite.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.rq.satellite.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 推演进程")
@RestController
@RequestMapping("/bq/process")
@Validated
public class ProcessController {

    @Resource
    private ProcessService processService;

    @PostMapping("/create")
    @Operation(summary = "创建推演进程")
    //@PreAuthorize("@ss.hasPermission('bd:process:create')")
    public CommonResult<Long> createProcess(@Valid @RequestBody ProcessSaveReqVO createReqVO) {
        return success(processService.createProcess(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新推演进程")
    @PreAuthorize("@ss.hasPermission('bd:process:update')")
    public CommonResult<Boolean> updateProcess(@Valid @RequestBody ProcessSaveReqVO updateReqVO) {
        processService.updateProcess(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除推演进程")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bd:process:delete')")
    public CommonResult<Boolean> deleteProcess(@RequestParam("id") Long id) {
        processService.deleteProcess(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得推演进程")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bd:process:query')")
    public CommonResult<ProcessRespVO> getProcess(@RequestParam("id") Long id) {
        ProcessDO process = processService.getProcess(id);
        // 组装fs物质数据
        ProcessRespVO respVO = processService.getProcessFsFileId(id);
        BeanUtils.copyProperties(process, respVO);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得推演进程分页")
    // @PreAuthorize("@ss.hasPermission('bd:process:query')")
    public CommonResult<PageResult<ProcessRespVO>> getProcessPage(@Valid ProcessPageReqVO pageReqVO) {
        PageResult<ProcessDO> pageResult = processService.getProcessPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出推演进程 Excel")
    //@PreAuthorize("@ss.hasPermission('bd:process:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessExcel(@Valid ProcessPageReqVO pageReqVO,
                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessDO> list = processService.getProcessPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "推演进程.xls", "数据", ProcessRespVO.class,
                BeanUtils.toBean(list, ProcessRespVO.class));
    }

}