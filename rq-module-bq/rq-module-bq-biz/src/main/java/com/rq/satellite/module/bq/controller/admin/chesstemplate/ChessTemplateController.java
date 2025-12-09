package com.rq.satellite.module.bq.controller.admin.chesstemplate;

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

import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplate.ChessTemplateDO;
import com.rq.satellite.module.bq.service.chesstemplate.ChessTemplateService;

@Tag(name = "管理后台 - 棋子模板")
@RestController
@RequestMapping("/bq/chess-template")
@Validated
public class ChessTemplateController {

    @Resource
    private ChessTemplateService chessTemplateService;

    @PostMapping("/create")
    @Operation(summary = "创建棋子模板")
    //@PreAuthorize("@ss.hasPermission('bq:chess-template:create')")
    public CommonResult<Long> createChessTemplate(@Valid @RequestBody ChessTemplateSaveReqVO createReqVO) {
        return success(chessTemplateService.createChessTemplate(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新棋子模板")
    @PreAuthorize("@ss.hasPermission('bq:chess-template:update')")
    public CommonResult<Boolean> updateChessTemplate(@Valid @RequestBody ChessTemplateSaveReqVO updateReqVO) {
        chessTemplateService.updateChessTemplate(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除棋子模板")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:chess-template:delete')")
    public CommonResult<Boolean> deleteChessTemplate(@RequestParam("id") Long id) {
        chessTemplateService.deleteChessTemplate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得棋子模板")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:chess-template:query')")
    public CommonResult<ChessTemplateRespVO> getChessTemplate(@RequestParam("id") Long id) {
        ChessTemplateRespVO chessTemplate = chessTemplateService.getChessTemplate(id);
        return success(BeanUtils.toBean(chessTemplate, ChessTemplateRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得棋子模板分页")
   // @PreAuthorize("@ss.hasPermission('bq:chess-template:query')")
    public CommonResult<PageResult<ChessTemplateRespVO>> getChessTemplatePage(@Valid ChessTemplatePageReqVO pageReqVO) {
        PageResult<ChessTemplateDO> pageResult = chessTemplateService.getChessTemplatePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ChessTemplateRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出棋子模板 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:chess-template:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportChessTemplateExcel(@Valid ChessTemplatePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ChessTemplateDO> list = chessTemplateService.getChessTemplatePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "棋子模板.xls", "数据", ChessTemplateRespVO.class,
                        BeanUtils.toBean(list, ChessTemplateRespVO.class));
    }

    @GetMapping("/simple-chess-template")
    @Operation(summary = "获得棋子模板简单列表")
    public CommonResult<List<ChessTemplateRespVO>> getSimpleChessTemplate(ChessTemplateRespVO req) {
        List<ChessTemplateRespVO> list = chessTemplateService.getSimpleChessTemplate(req);
        return success(list);
    }

    @GetMapping("/attribute-name-map")
    @Operation(summary = "获得棋子模板属性名称")
    public CommonResult<Map<String,String>> getAttributeNameMap(@RequestParam String modelCode) {
        Map<String,String> map = chessTemplateService.getAttributeNameMap(modelCode);
        return success(map);
    }


}