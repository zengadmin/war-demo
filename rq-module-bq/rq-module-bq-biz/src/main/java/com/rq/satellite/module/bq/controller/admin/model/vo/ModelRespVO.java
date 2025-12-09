package com.rq.satellite.module.bq.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 模型信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ModelRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "名称")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "模型代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模型代码")
    private String code;

    @Schema(description = "分类类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("分类类型")
    private String category;

    @Schema(description = "地图类型 zy zs")
    private String mapType;

    @Schema(description = "父类模型代码")
    @ExcelProperty("父类模型代码")
    private String parentCode;

    @Schema(description = "描述", example = "你说的对")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "独立建表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("独立建表")
    private Integer alone;

    @Schema(description = "模型实例表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模型实例表")
    private String modelTable;

    @Schema(description = "模型实例属性表", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模型实例属性表")
    private String attributeTable;

    @Schema(description = "是否初始化数据", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否初始化数据")
    private Integer initialize;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("数据版本")
    private Integer ver;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}