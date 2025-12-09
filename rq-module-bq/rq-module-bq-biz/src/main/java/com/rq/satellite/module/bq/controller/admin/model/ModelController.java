package com.rq.satellite.module.bq.controller.admin.model;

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

import com.rq.satellite.module.bq.controller.admin.model.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.model.ModelDO;
import com.rq.satellite.module.bq.service.model.ModelService;

@Tag(name = "管理后台 - 模型信息")
@RestController
@RequestMapping("/bq/model")
@Validated
public class ModelController {

    @Resource
    private ModelService modelService;

    @PostMapping("/create")
    @Operation(summary = "创建模型信息")
    //@PreAuthorize("@ss.hasPermission('bq:model:create')")
    public CommonResult<Long> createModel(@Valid @RequestBody ModelSaveReqVO createReqVO) {
        return success(modelService.createModel(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新模型信息")
    @PreAuthorize("@ss.hasPermission('bq:model:update')")
    public CommonResult<Boolean> updateModel(@Valid @RequestBody ModelSaveReqVO updateReqVO) {
        modelService.updateModel(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除模型信息")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:model:delete')")
    public CommonResult<Boolean> deleteModel(@RequestParam("id") Long id) {
        modelService.deleteModel(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得模型信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:model:query')")
    public CommonResult<ModelRespVO> getModel(@RequestParam("id") Long id) {
        ModelDO model = modelService.getModel(id);
        return success(BeanUtils.toBean(model, ModelRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得模型信息分页")
   // @PreAuthorize("@ss.hasPermission('bq:model:query')")
    public CommonResult<PageResult<ModelRespVO>> getModelPage(@Valid ModelPageReqVO pageReqVO) {
        PageResult<ModelDO> pageResult = modelService.getModelPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ModelRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出模型信息 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:model:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportModelExcel(@Valid ModelPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ModelDO> list = modelService.getModelPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "模型信息.xls", "数据", ModelRespVO.class,
                        BeanUtils.toBean(list, ModelRespVO.class));
    }

    /**
     * 根据分类类型获得模型信息
     */
    @GetMapping("/get-model-by-category")
    @Operation(summary = "根据分类类型获得模型信息")
    public CommonResult<List<ModelRespVO>> getModelByCategory(@RequestParam String category) {
        List<ModelDO> pageResult = modelService.getModelByCategory(category);
        return success(BeanUtils.toBean(pageResult, ModelRespVO.class));
    }

}