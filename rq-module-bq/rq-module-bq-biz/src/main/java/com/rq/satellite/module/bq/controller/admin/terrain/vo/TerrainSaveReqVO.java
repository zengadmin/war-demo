package com.rq.satellite.module.bq.controller.admin.terrain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 地形设置新增/修改 Request VO")
@Data
public class TerrainSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "24272")
    private Long id;

    @Schema(description = "地形", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "地形不能为空")
    private String terrain;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "地图类型不能为空")
    private String mapType;


    @Schema(description = "地形code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "地形code不能为空")
    private String terrainCode;

    @Schema(description = "填充颜色", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "填充颜色不能为空")
    private String color;

    @Schema(description = "绘制方式", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "绘制方式不能为空")
    private String renderMethod;

    @Schema(description = "排序")
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "高程设置", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "高程设置不能为空")
    private Double elevation;

}