package com.rq.satellite.module.bq.controller.admin.chessorganize;

import cn.hutool.core.lang.tree.Tree;
import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.excel.core.util.ExcelUtils;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeRespVO;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chessorganize.ChessOrganizeDO;
import com.rq.satellite.module.bq.service.chessorganize.ChessOrganizeService;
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

@Tag(name = "管理后台 - 棋子编成")
@RestController
@RequestMapping("/bq/chess-organize")
@Validated
public class ChessOrganizeController {

    @Resource
    private ChessOrganizeService chessOrganizeService;

    @PostMapping("/create")
    @Operation(summary = "创建棋子编成")
    //@PreAuthorize("@ss.hasPermission('bd:chess-organize:create')")
    public CommonResult<Long> createChessOrganize(@Valid @RequestBody ChessOrganizeSaveReqVO createReqVO) {
        return success(chessOrganizeService.createChessOrganize(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新棋子编成")
    @PreAuthorize("@ss.hasPermission('bd:chess-organize:update')")
    public CommonResult<Boolean> updateChessOrganize(@Valid @RequestBody ChessOrganizeSaveReqVO updateReqVO) {
        chessOrganizeService.updateChessOrganize(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除棋子编成")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bd:chess-organize:delete')")
    public CommonResult<Boolean> deleteChessOrganize(@RequestParam("id") Long id) {
        chessOrganizeService.deleteChessOrganize(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得棋子编成")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bd:chess-organize:query')")
    public CommonResult<ChessOrganizeRespVO> getChessOrganize(@RequestParam("id") Long id) {
        ChessOrganizeDO chessOrganize = chessOrganizeService.getChessOrganize(id);
        return success(BeanUtils.toBean(chessOrganize, ChessOrganizeRespVO.class)
                .setChessOrganize(chessOrganizeService.getChessOrganizeTree((long) id)));
    }

    @GetMapping("/get-extra")
    @Operation(summary = "获得棋子编成-包含棋子属性")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bd:chess-organize:query')")
    public CommonResult<ChessOrganizeRespVO> getChessOrganizeExtra(@RequestParam("id") Long id) {
        ChessOrganizeDO chessOrganize = chessOrganizeService.getChessOrganize(id);
        return success(BeanUtils.toBean(chessOrganize, ChessOrganizeRespVO.class)
                .setChessOrganize(chessOrganizeService.getChessOrganizeTreeExtra((long) id)));
    }

    @GetMapping("/page")
    @Operation(summary = "获得棋子编成分页")
    // @PreAuthorize("@ss.hasPermission('bd:chess-organize:query')")
    public CommonResult<PageResult<ChessOrganizeRespVO>> getChessOrganizePage(@Valid ChessOrganizePageReqVO pageReqVO) {
        PageResult<ChessOrganizeDO> pageResult = chessOrganizeService.getChessOrganizePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ChessOrganizeRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得棋子编成列表")
    public CommonResult<List<ChessOrganizeRespVO>> getChessOrganizeList(@Valid ChessOrganizePageReqVO pageReqVO) {
        List<ChessOrganizeDO> list = chessOrganizeService.getChessOrganizeList(pageReqVO);
        return success(BeanUtils.toBean(list, ChessOrganizeRespVO.class));
    }

    @GetMapping("/tree")
    @Operation(summary = "获得棋子编成树")
    public CommonResult<List<Tree<String>>> getChessOrganizeTree(@RequestParam("id") Long chessOrganizeId) {
        return success(chessOrganizeService.getChessOrganizeTree(chessOrganizeId));
    }


    @GetMapping("/tree-extra")
    @Operation(summary = "获得棋子编成树-包含棋子属性")
    public CommonResult<List<Tree<String>>> getChessOrganizeTreeExtra(@RequestParam("id") Long chessOrganizeId) {
        return success(chessOrganizeService.getChessOrganizeTreeExtra(chessOrganizeId));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出棋子编成 Excel")
    //@PreAuthorize("@ss.hasPermission('bd:chess-organize:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportChessOrganizeExcel(@Valid ChessOrganizePageReqVO pageReqVO,
                                         HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ChessOrganizeDO> list = chessOrganizeService.getChessOrganizePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "棋子编成.xls", "数据", ChessOrganizeRespVO.class,
                BeanUtils.toBean(list, ChessOrganizeRespVO.class));
    }

}