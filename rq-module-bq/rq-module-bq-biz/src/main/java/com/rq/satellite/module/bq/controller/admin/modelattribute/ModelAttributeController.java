package com.rq.satellite.module.bq.controller.admin.modelattribute;

import com.rq.satellite.module.bq.controller.admin.model.vo.ModelRespVO;
import com.rq.satellite.module.bq.dal.dataobject.model.ModelDO;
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

import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.modelattribute.ModelAttributeDO;
import com.rq.satellite.module.bq.service.modelattribute.ModelAttributeService;

@Tag(name = "管理后台 - 模型属性")
@RestController
@RequestMapping("/bq/model-attribute")
@Validated
public class ModelAttributeController {

    @Resource
    private ModelAttributeService modelAttributeService;

    @PostMapping("/create")
    @Operation(summary = "创建模型属性")
    //@PreAuthorize("@ss.hasPermission('bq:model-attribute:create')")
    public CommonResult<Long> createModelAttribute(@Valid @RequestBody ModelAttributeSaveReqVO createReqVO) {
        return success(modelAttributeService.createModelAttribute(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新模型属性")
    @PreAuthorize("@ss.hasPermission('bq:model-attribute:update')")
    public CommonResult<Boolean> updateModelAttribute(@Valid @RequestBody ModelAttributeSaveReqVO updateReqVO) {
        modelAttributeService.updateModelAttribute(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除模型属性")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:model-attribute:delete')")
    public CommonResult<Boolean> deleteModelAttribute(@RequestParam("id") Long id) {
        modelAttributeService.deleteModelAttribute(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得模型属性")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:model-attribute:query')")
    public CommonResult<ModelAttributeRespVO> getModelAttribute(@RequestParam("id") Long id) {
        ModelAttributeDO modelAttribute = modelAttributeService.getModelAttribute(id);
        return success(BeanUtils.toBean(modelAttribute, ModelAttributeRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得模型属性分页")
   // @PreAuthorize("@ss.hasPermission('bq:model-attribute:query')")
    public CommonResult<PageResult<ModelAttributeRespVO>> getModelAttributePage(@Valid ModelAttributePageReqVO pageReqVO) {
        PageResult<ModelAttributeDO> pageResult = modelAttributeService.getModelAttributePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ModelAttributeRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出模型属性 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:model-attribute:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportModelAttributeExcel(@Valid ModelAttributePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ModelAttributeDO> list = modelAttributeService.getModelAttributePage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "模型属性.xls", "数据", ModelAttributeRespVO.class,
                        BeanUtils.toBean(list, ModelAttributeRespVO.class));
    }


    @GetMapping("/get-attribute-by-model-code")
    @Operation(summary = "根据modelCode获取属性")
    public CommonResult<Map<String, List<ModelAttributeRespVO>>> getAttributeByModelCode(@RequestParam String modelCode) {
        Map<String, List<ModelAttributeRespVO>> groupMap = modelAttributeService.getAttributeByModelCode(modelCode);
        return success(groupMap);
    }

}