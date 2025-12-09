package com.rq.satellite.module.bq.controller.admin.chess;

import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.excel.core.util.ExcelUtils;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessRespVO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chess.ChessDO;
import com.rq.satellite.module.bq.service.chess.ChessService;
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

@Tag(name = "管理后台 - 棋子")
@RestController
@RequestMapping("/bq/chess")
@Validated
public class ChessController {

    @Resource
    private ChessService chessService;

    @PostMapping("/create")
    @Operation(summary = "创建棋子")
    //@PreAuthorize("@ss.hasPermission('bq:chess:create')")
    public CommonResult<Long> createChess(@Valid @RequestBody ChessSaveReqVO createReqVO) {
        return success(chessService.createChess(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新棋子基本信息")
    @PreAuthorize("@ss.hasPermission('bq:chess:update')")
    public CommonResult<Boolean> updateChess(@Valid @RequestBody ChessSaveReqVO updateReqVO) {
        chessService.updateChess(updateReqVO);
        return success(true);
    }


    @PutMapping("/updateChessTemplate")
    //@Operation(summary = "更新棋子模板")
//    @PreAuthorize("@ss.hasPermission('bq:chess:updateChessTemplate')")
    public CommonResult<Boolean> updateChessTemplate(@Valid @RequestBody ChessSaveReqVO updateReqVO) {
        chessService.updateChessTemplate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除棋子")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:chess:delete')")
    public CommonResult<Boolean> deleteChess(@RequestParam("id") Long id) {
        chessService.deleteChess(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得棋子")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:chess:query')")
    public CommonResult<ChessRespVO> getChess(@RequestParam("id") Long id) {

        return success(chessService.getChess(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得棋子分页")
    // @PreAuthorize("@ss.hasPermission('bq:chess:query')")
    public CommonResult<PageResult<ChessRespVO>> getChessPage(@Valid ChessPageReqVO pageReqVO) {
        PageResult<ChessRespVO> pageResult = chessService.getChessPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ChessRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得棋子列表")
    public CommonResult<List<ChessRespVO>> getChessList(@Valid ChessPageReqVO pageReqVO) {
        List<ChessDO> list = chessService.getChessList(pageReqVO);
        return success(BeanUtils.toBean(list, ChessRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出棋子 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:chess:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportChessExcel(@Valid ChessPageReqVO pageReqVO,
                                 HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ChessRespVO> list = chessService.getChessPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "棋子.xls", "数据", ChessRespVO.class,
                BeanUtils.toBean(list, ChessRespVO.class));
    }

}