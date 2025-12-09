package com.rq.satellite.module.bq.controller.admin.terrain;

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

import com.rq.satellite.module.bq.controller.admin.terrain.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.terrain.TerrainDO;
import com.rq.satellite.module.bq.service.terrain.TerrainService;

@Tag(name = "管理后台 - 地形设置")
@RestController
@RequestMapping("/bq/terrain")
@Validated
public class TerrainController {

    @Resource
    private TerrainService terrainService;

    @PostMapping("/create")
    @Operation(summary = "创建地形设置")
    //@PreAuthorize("@ss.hasPermission('bq:terrain:create')")
    public CommonResult<Long> createTerrain(@Valid @RequestBody TerrainSaveReqVO createReqVO) {
        return success(terrainService.createTerrain(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新地形设置")
    @PreAuthorize("@ss.hasPermission('bq:terrain:update')")
    public CommonResult<Boolean> updateTerrain(@Valid @RequestBody TerrainSaveReqVO updateReqVO) {
        terrainService.updateTerrain(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除地形设置")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:terrain:delete')")
    public CommonResult<Boolean> deleteTerrain(@RequestParam("id") Long id) {
        terrainService.deleteTerrain(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得地形设置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:terrain:query')")
    public CommonResult<TerrainRespVO> getTerrain(@RequestParam("id") Long id) {
        TerrainDO terrain = terrainService.getTerrain(id);
        return success(BeanUtils.toBean(terrain, TerrainRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得地形设置分页")
   // @PreAuthorize("@ss.hasPermission('bq:terrain:query')")
    public CommonResult<PageResult<TerrainRespVO>> getTerrainPage(@Valid TerrainPageReqVO pageReqVO) {
        PageResult<TerrainDO> pageResult = terrainService.getTerrainPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, TerrainRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得地形设置分页")
    // @PreAuthorize("@ss.hasPermission('bq:terrain:query')")
    public CommonResult<List<TerrainRespVO>> list(TerrainRespVO req) {
        List<TerrainDO> list = terrainService.list(req);
        return success(BeanUtils.toBean(list, TerrainRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出地形设置 Excel")
    //@PreAuthorize("@ss.hasPermission('bq:terrain:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportTerrainExcel(@Valid TerrainPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<TerrainDO> list = terrainService.getTerrainPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "地形设置.xls", "数据", TerrainRespVO.class,
                        BeanUtils.toBean(list, TerrainRespVO.class));
    }

}