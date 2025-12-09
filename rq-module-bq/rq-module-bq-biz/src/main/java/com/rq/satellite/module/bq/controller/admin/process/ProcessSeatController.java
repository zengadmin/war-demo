package com.rq.satellite.module.bq.controller.admin.process;

import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.excel.core.util.ExcelUtils;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessSeatDO;
import com.rq.satellite.module.bq.service.process.ProcessSeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static com.rq.satellite.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.rq.satellite.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 推演进程席位")
@RestController
@RequestMapping("/bq/process-seat")
@Validated
public class ProcessSeatController {

    @Resource
    private ProcessSeatService processSeatService;

    @PostMapping("/create")
    @Operation(summary = "创建推演进程席位")
    //@PreAuthorize("@ss.hasPermission('bd:process-seat:create')")
    public CommonResult<Long> createProcessSeat(@Valid @RequestBody ProcessSeatSaveReqVO createReqVO) {
        return success(processSeatService.createProcessSeat(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新推演进程席位")
//    @PreAuthorize("@ss.hasPermission('bd:process-seat:update')")
    public CommonResult<Boolean> updateProcessSeat(@Valid @RequestBody ProcessSeatSaveReqVO updateReqVO) {
        processSeatService.updateProcessSeat(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除推演进程席位")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bd:process-seat:delete')")
    public CommonResult<Boolean> deleteProcessSeat(@RequestParam("id") Long id) {
        processSeatService.deleteProcessSeat(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得推演进程席位")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bd:process-seat:query')")
    public CommonResult<ProcessSeatRespVO> getProcessSeat(@RequestParam("id") Long id) {
        ProcessSeatDO processSeat = processSeatService.getProcessSeat(id);
        return success(BeanUtils.toBean(processSeat, ProcessSeatRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得推演进程席位分页")
    // @PreAuthorize("@ss.hasPermission('bd:process-seat:query')")
    public CommonResult<PageResult<ProcessSeatRespVO>> getProcessSeatPage(@Valid ProcessSeatPageReqVO pageReqVO) {
        PageResult<ProcessSeatDO> pageResult = processSeatService.getProcessSeatPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessSeatRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得推演进程席位列表")
    public CommonResult<List<ProcessSeatRespVO>> getProcessSeatList(@Valid ProcessSeatPageReqVO pageReqVO) {
        List<ProcessSeatDO> list = processSeatService.getProcessSeatList(pageReqVO);
        return success(BeanUtils.toBean(list, ProcessSeatRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出推演进程席位 Excel")
    //@PreAuthorize("@ss.hasPermission('bd:process-seat:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessSeatExcel(@Valid ProcessSeatPageReqVO pageReqVO,
                                       HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessSeatDO> list = processSeatService.getProcessSeatPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "推演进程席位.xls", "数据", ProcessSeatRespVO.class,
                BeanUtils.toBean(list, ProcessSeatRespVO.class));
    }


}