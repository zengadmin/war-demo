package com.rq.satellite.module.bq.controller.admin.modelattribute.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 模型属性新增/修改 Request VO")
@Data
public class ModelAttributeSaveReqVO {

    @Schema(description = "[id]", requiredMode = Schema.RequiredMode.REQUIRED, example = "14759")
    private Long id;

    @Schema(description = "模型代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型代码不能为空")
    private String modelCode;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "属性代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "属性代码不能为空")
    private String code;

    @Schema(description = "父属性代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "父属性代码不能为空")
    private String parentCode;

    @Schema(description = "前端组件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "前端组件类型不能为空")
    private String uiType;

    @Schema(description = "数据库类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "数据库类型不能为空")
    private String dbType;

    @Schema(description = "数据源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "数据源类型不能为空")
    private String sourceType;

    @Schema(description = "数据源外配置-字典代码/接口地址/自定义选项", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "数据源外配置-字典代码/接口地址/自定义选项不能为空")
    private String sourceExtend;

    @Schema(description = "是否数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否数组不能为空")
    private Integer isArr;

    @Schema(description = "不可为空", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "不可为空不能为空")
    private Integer notNullable;

    @Schema(description = "联动目标字段")
    private String cascadeCode;

    @Schema(description = "联动字段对应接口参数")
    private String cascadeParam;

    @Schema(description = "是否用于查询")
    private Integer isSearch;

    @Schema(description = "描述", example = "你说的对")
    private String description;

    @Schema(description = "属性分组id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10524")
    @NotNull(message = "属性分组id不能为空")
    private Integer groupId;

    @Schema(description = "默认值；modifiable=0时必填")
    private String defaultValue;

    @Schema(description = "是否可修改(1: 可改，0: 不可改;不可修改时,仅可查看", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否可修改(1: 可改，0: 不可改;不可修改时,仅可查看不能为空")
    private Integer modifiable;

    @Schema(description = "步长", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "步长不能为空")
    private Integer step;

    @Schema(description = "是否隐藏字段", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否隐藏字段不能为空")
    private Integer hide;

    @Schema(description = "最小值")
    private Integer min;

    @Schema(description = "最大值(int/long)/最大长度(其他)")
    private Integer max;

    @Schema(description = "单位")
    private String unit;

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