package com.rq.satellite.module.bq.controller.admin.country.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 元数据国家新增/修改 Request VO")
@Data
public class CountrySaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "18633")
    private Integer id;

    @Schema(description = "国家/地区名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "国家/地区名称不能为空")
    private String name;

    @Schema(description = "国家代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "国家代码不能为空")
    private String code;

    @Schema(description = "显示名称", example = "赵六")
    private String showName;

    @Schema(description = "国家颜色")
    private String showColor;

    @Schema(description = "国家概述")
    private String summary;

    @Schema(description = "国旗 (1:1)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "国旗 (1:1)不能为空")
    private Integer attachmentId1;

    @Schema(description = "国旗 (4:3)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "国旗 (4:3)不能为空")
    private Integer attachmentId2;

    @Schema(description = "国家战斗力系数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "国家战斗力系数不能为空")
    private Integer efficiency;

    @Schema(description = "是否初始化数据(1:是, 不可删除; 0:不是)", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否初始化数据(1:是, 不可删除; 0:不是)不能为空")
    private Integer initialize;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "数据版本不能为空")
    private Integer ver;

}