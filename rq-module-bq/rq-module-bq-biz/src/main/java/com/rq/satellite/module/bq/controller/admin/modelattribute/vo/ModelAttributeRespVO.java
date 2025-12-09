package com.rq.satellite.module.bq.controller.admin.modelattribute.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 模型属性 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ModelAttributeRespVO {

    @Schema(description = "[id]", requiredMode = Schema.RequiredMode.REQUIRED, example = "14759")
    @ExcelProperty("[id]")
    private Long id;

    @Schema(description = "模型代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模型代码")
    private String modelCode;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "属性代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("属性代码")
    private String code;

    @Schema(description = "父属性代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("父属性代码")
    private String parentCode;

    @Schema(description = "前端组件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("前端组件类型")
    private String uiType;

    @Schema(description = "数据库类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("数据库类型")
    private String dbType;

    @Schema(description = "数据源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("数据源类型")
    private String sourceType;

    @Schema(description = "数据源外配置-字典代码/接口地址/自定义选项", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("数据源外配置-字典代码/接口地址/自定义选项")
    private String sourceExtend;

    @Schema(description = "是否数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否数组")
    private Integer isArr;

    @Schema(description = "不可为空", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("不可为空")
    private Integer notNullable;

    @Schema(description = "联动目标字段")
    @ExcelProperty("联动目标字段")
    private String cascadeCode;

    @Schema(description = "联动字段对应接口参数")
    @ExcelProperty("联动字段对应接口参数")
    private String cascadeParam;

    @Schema(description = "是否用于查询")
    @ExcelProperty("是否用于查询")
    private Integer isSearch;

    @Schema(description = "描述", example = "你说的对")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "属性分组id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10524")
    @ExcelProperty("属性分组id")
    private Integer groupId;

    @Schema(description = "属性分组名称")
    @ExcelProperty("属性分组名称")
    private String groupName;

    @Schema(description = "默认值；modifiable=0时必填")
    @ExcelProperty("默认值；modifiable=0时必填")
    private String defaultValue;

    @Schema(description = "是否可修改(1: 可改，0: 不可改;不可修改时,仅可查看", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否可修改(1: 可改，0: 不可改;不可修改时,仅可查看")
    private Integer modifiable;

    @Schema(description = "步长", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("步长")
    private Integer step;

    @Schema(description = "是否隐藏字段", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否隐藏字段")
    private Integer hide;

    @Schema(description = "最小值")
    @ExcelProperty("最小值")
    private Integer min;

    @Schema(description = "最大值(int/long)/最大长度(其他)")
    @ExcelProperty("最大值(int/long)/最大长度(其他)")
    private Integer max;

    @Schema(description = "单位")
    @ExcelProperty("单位")
    private String unit;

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