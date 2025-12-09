package com.rq.satellite.module.bq.controller.admin.terrain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 地形设置 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TerrainRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "24272")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "地形")
    @ExcelProperty("地形")
    private String terrain;

    @Schema(description = "地图类型")
    @ExcelProperty("地图类型")
    private String mapType;

    @Schema(description = "地形code", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("地形code")
    private String terrainCode;

    @Schema(description = "填充颜色")
    @ExcelProperty("填充颜色")
    private String color;

    @Schema(description = "绘制方式")
    @ExcelProperty("绘制方式")
    private String renderMethod;

    @Schema(description = "高程设置")
    @ExcelProperty("高程设置")
    private Double elevation;

    @Schema(description = "排序")
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}