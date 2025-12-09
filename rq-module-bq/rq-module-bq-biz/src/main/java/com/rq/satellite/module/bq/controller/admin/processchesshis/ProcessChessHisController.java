package com.rq.satellite.module.bq.controller.admin.processchesshis;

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

import com.rq.satellite.module.bq.controller.admin.processchesshis.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processchesshis.ProcessChessHisDO;
import com.rq.satellite.module.bq.service.processchesshis.ProcessChessHisService;

@Tag(name = "管理后台 - 推演进程棋子表历史记录")
@RestController
@RequestMapping("/bq/process-chess-his")
@Validated
public class ProcessChessHisController {

    @Resource
    private ProcessChessHisService processChessHisService;

    @PostMapping("/create")
    @Operation(summary = "创建推演进程棋子表历史记录")
    //@PreAuthorize("@ss.hasPermission('bq:process-chess-his:create')")
    public CommonResult<Long> createProcessChessHis(@Valid @RequestBody ProcessChessHisSaveReqVO createReqVO) {
        return success(processChessHisService.createProcessChessHis(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新推演进程棋子表历史记录")
    @PreAuthorize("@ss.hasPermission('bq:process-chess-his:update')")
    public CommonResult<Boolean> updateProcessChessHis(@Valid @RequestBody ProcessChessHisSaveReqVO updateReqVO) {
        processChessHisService.updateProcessChessHis(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除推演进程棋子表历史记录")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:process-chess-his:delete')")
    public CommonResult<Boolean> deleteProcessChessHis(@RequestParam("id") Long id) {
        processChessHisService.deleteProcessChessHis(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得推演进程棋子表历史记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:process-chess-his:query')")
    public CommonResult<ProcessChessHisRespVO> getProcessChessHis(@RequestParam("id") Long id) {
        ProcessChessHisDO processChessHis = processChessHisService.getProcessChessHis(id);
        return success(BeanUtils.toBean(processChessHis, ProcessChessHisRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得推演进程棋子表历史记录分页")
   // @PreAuthorize("@ss.hasPermission('bq:process-chess-his:query')")
    public CommonResult<PageResult<ProcessChessHisRespVO>> getProcessChessHisPage(@Valid ProcessChessHisPageReqVO pageReqVO) {
        PageResult<ProcessChessHisDO> pageResult = processChessHisService.getProcessChessHisPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessChessHisRespVO.class));
    }

    @GetMapping("/getList")
    @Operation(summary = "获得推演进程棋子表历史记录")
    public CommonResult<List<ProcessChessHisRespVO>> getList(@Valid ProcessChessHisRespVO respVO) {
        List<ProcessChessHisDO> rlt = processChessHisService.getList(respVO);
        return success(BeanUtils.toBean(rlt, ProcessChessHisRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出推演进程棋子表历史记录 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:process-chess-his:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessChessHisExcel(@Valid ProcessChessHisPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessChessHisDO> list = processChessHisService.getProcessChessHisPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "推演进程棋子表历史记录.xls", "数据", ProcessChessHisRespVO.class,
                        BeanUtils.toBean(list, ProcessChessHisRespVO.class));
    }

}