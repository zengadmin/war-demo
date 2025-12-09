package com.rq.satellite.module.bq.controller.admin.process;

import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.excel.core.util.ExcelUtils;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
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

@Tag(name = "管理后台 - 推演进程棋子")
@RestController
@RequestMapping("/bq/process-chess")
@Validated
public class ProcessChessController {

    @Resource
    private ProcessChessService processChessService;

    @PostMapping("/create")
    @Operation(summary = "创建推演进程棋子")
    //@PreAuthorize("@ss.hasPermission('bd:process-chess:create')")
    public CommonResult<Long> createProcessChess(@Valid @RequestBody ProcessChessSaveReqVO createReqVO) {
        return success(processChessService.createProcessChess(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新推演进程棋子")
    @PreAuthorize("@ss.hasPermission('bd:process-chess:update')")
    public CommonResult<Boolean> updateProcessChess(@Valid @RequestBody ProcessChessSaveReqVO updateReqVO) {
        processChessService.updateProcessChess(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除推演进程棋子")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bd:process-chess:delete')")
    public CommonResult<Boolean> deleteProcessChess(@RequestParam("id") Long id) {
        processChessService.deleteProcessChess(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得推演进程棋子")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bd:process-chess:query')")
    public CommonResult<ProcessChessRespVO> getProcessChess(@RequestParam("id") Long id) {
        ProcessChessDO processChess = processChessService.getProcessChess(id);
        return success(BeanUtils.toBean(processChess, ProcessChessRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得推演进程棋子分页")
    // @PreAuthorize("@ss.hasPermission('bd:process-chess:query')")
    public CommonResult<PageResult<ProcessChessRespVO>> getProcessChessPage(@Valid ProcessChessPageReqVO pageReqVO) {
        PageResult<ProcessChessDO> pageResult = processChessService.getProcessChessPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ProcessChessRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出推演进程棋子 Excel")
    //@PreAuthorize("@ss.hasPermission('bd:process-chess:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportProcessChessExcel(@Valid ProcessChessPageReqVO pageReqVO,
                                        HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ProcessChessDO> list = processChessService.getProcessChessPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "推演进程棋子.xls", "数据", ProcessChessRespVO.class,
                BeanUtils.toBean(list, ProcessChessRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "查询推演进程棋子")
    public CommonResult<List<ProcessChessRespVO>> selectProcessChessList(ProcessChessSaveReqVO processChessSaveReqVO) {
        List<ProcessChessDO> processChessList = processChessService.getProcessChessList(processChessSaveReqVO);
        return success(BeanUtils.toBean(processChessList, ProcessChessRespVO.class));
    }
    @GetMapping("/list-extra")
    @Operation(summary = "查询推演进程棋子")
    public CommonResult<List<ProcessChessRespVO>> selectProcessChessListExtra(ProcessChessSaveReqVO processChessSaveReqVO) {
        List<ProcessChessRespVO> processChessList = processChessService.getProcessChessListExtra(processChessSaveReqVO);
        return success(processChessList);
    }


    /**
     * 根据进程id和棋子id获取棋子属性
     *
     * @param processId 进程id
     * @param chessId 棋子id
     */
    @GetMapping("/chess-props")
    public CommonResult<ChessEntityVO> getChessProps(@RequestParam Long processId, @RequestParam Long chessId) {
        return success(processChessService.getChessProps(processId, chessId));
    }

    /**
     * 更新棋子属性
     */
    @PostMapping("/update-chess-props")
    public CommonResult<ChessEntityVO> updateChessProps(@RequestBody ChessEntityVO chessEntityVO) {
        processChessService.updateChessProps(chessEntityVO);
        return success();
    }

}