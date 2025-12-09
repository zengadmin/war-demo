package com.rq.satellite.module.bq.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 模型信息新增/修改 Request VO")
@Data
public class ModelSaveReqVO {

    @Schema(description = "[id]", requiredMode = Schema.RequiredMode.REQUIRED, example = "25919")
    private Long id;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "模型代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型代码不能为空")
    private String code;

    @Schema(description = "分类类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "分类类型不能为空")
    private String category;

    @Schema(description = "地图类型 zy zs")
    @NotEmpty(message = "地图类型 zy zs")
    private String mapType;

    @Schema(description = "父类模型代码")
    private String parentCode;

    @Schema(description = "描述", example = "你说的对")
    private String description;

    @Schema(description = "独立建表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "独立建表不能为空")
    private Integer alone;

    @Schema(description = "模型实例表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型实例表不能为空")
    private String modelTable;

    @Schema(description = "模型实例属性表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型实例属性表不能为空")
    private String attributeTable;

    @Schema(description = "是否初始化数据", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否初始化数据不能为空")
    private Integer initialize;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "数据版本不能为空")
    private Integer ver;

}