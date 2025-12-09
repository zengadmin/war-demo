package com.rq.satellite.module.bq.controller.admin.chesspackage;

import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackagePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackageRespVO;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackageSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chesspackage.ChessPackageDO;
import com.rq.satellite.module.bq.service.chesspackage.ChessPackageService;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import java.util.*;
import java.io.IOException;

import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import static com.rq.satellite.framework.common.pojo.CommonResult.success;

import com.rq.satellite.framework.excel.core.util.ExcelUtils;

import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import static com.rq.satellite.framework.apilog.core.enums.OperateTypeEnum.*;

@Tag(name = "管理后台 - 棋子包")
@RestController
@RequestMapping("/bq/chess-package")
@Validated
public class ChessPackageController {

    @Resource
    private ChessPackageService chessPackageService;

    @PostMapping("/create")
    @Operation(summary = "创建棋子包")
    //@PreAuthorize("@ss.hasPermission('bd:chess-package:create')")
    public CommonResult<Long> createChessPackage(@Valid @RequestBody ChessPackageSaveReqVO createReqVO) {
        return success(chessPackageService.createChessPackage(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新棋子包")
    @PreAuthorize("@ss.hasPermission('bd:chess-package:update')")
    public CommonResult<Boolean> updateChessPackage(@Valid @RequestBody ChessPackageSaveReqVO updateReqVO) {
        chessPackageService.updateChessPackage(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除棋子包")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bd:chess-package:delete')")
    public CommonResult<Boolean> deleteChessPackage(@RequestParam("id") Long id) {
        chessPackageService.deleteChessPackage(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得棋子包")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bd:chess-package:query')")
    public CommonResult<ChessPackageRespVO> getChessPackage(@RequestParam("id") Long id) {
        return success(chessPackageService.getChessPackage(id));
    }

    @GetMapping("/list-all")
    @Operation(summary = "获得所有棋子包")
    public CommonResult<List<ChessPackageRespVO>> listAll(String type) {
        List<ChessPackageDO> list =  chessPackageService.listAll(type);
        return success(BeanUtils.toBean(list, ChessPackageRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得棋子包分页")
   // @PreAuthorize("@ss.hasPermission('bd:chess-package:query')")
    public CommonResult<PageResult<ChessPackageRespVO>> getChessPackagePage(@Valid ChessPackagePageReqVO pageReqVO) {
        PageResult<ChessPackageDO> pageResult = chessPackageService.getChessPackagePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ChessPackageRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出棋子包 Excel")
    //@PreAuthorize("@ss.hasPermission('bd:chess-package:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportChessPackageExcel(@Valid ChessPackagePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ChessPackageDO> list = chessPackageService.getChessPackagePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "棋子包.xls", "数据", ChessPackageRespVO.class,
                        BeanUtils.toBean(list, ChessPackageRespVO.class));
    }

}