package com.rq.satellite.module.bq.controller.admin.country.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 元数据国家 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CountryRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "18633")
    @ExcelProperty("id")
    private Integer id;

    @Schema(description = "国家/地区名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("国家/地区名称")
    private String name;

    @Schema(description = "国家代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("国家代码")
    private String code;

    @Schema(description = "显示名称", example = "赵六")
    @ExcelProperty("显示名称")
    private String showName;

    @Schema(description = "国家颜色")
    @ExcelProperty("国家颜色")
    private String showColor;

    @Schema(description = "国家概述")
    @ExcelProperty("国家概述")
    private String summary;

    @Schema(description = "国旗 (1:1)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("国旗 (1:1)")
    private Integer attachmentId1;

    @Schema(description = "国旗 (4:3)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("国旗 (4:3)")
    private Integer attachmentId2;

    @Schema(description = "国家战斗力系数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("国家战斗力系数")
    private Integer efficiency;

    @Schema(description = "是否初始化数据(1:是, 不可删除; 0:不是)", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否初始化数据(1:是, 不可删除; 0:不是)")
    private Integer initialize;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("数据版本")
    private Integer ver;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}