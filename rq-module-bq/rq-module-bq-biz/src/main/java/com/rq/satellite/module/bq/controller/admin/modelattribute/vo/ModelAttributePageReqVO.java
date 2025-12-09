package com.rq.satellite.module.bq.controller.admin.modelattribute.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 模型属性分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ModelAttributePageReqVO extends PageParam {

    @Schema(description = "模型代码")
    private String modelCode;

    @Schema(description = "名称", example = "张三")
    private String name;

    @Schema(description = "属性代码")
    private String code;

    @Schema(description = "父属性代码")
    private String parentCode;

    @Schema(description = "前端组件类型", example = "2")
    private String uiType;

    @Schema(description = "数据库类型", example = "2")
    private String dbType;

    @Schema(description = "数据源类型", example = "1")
    private String sourceType;

    @Schema(description = "数据源外配置-字典代码/接口地址/自定义选项")
    private String sourceExtend;

    @Schema(description = "是否数组")
    private Integer isArr;

    @Schema(description = "不可为空")
    private Integer notNullable;

    @Schema(description = "联动目标字段")
    private String cascadeCode;

    @Schema(description = "联动字段对应接口参数")
    private String cascadeParam;

    @Schema(description = "是否用于查询")
    private Integer isSearch;

    @Schema(description = "描述", example = "描述")
    private String description;

    @Schema(description = "属性分组id", example = "10524")
    private Integer groupId;

    @Schema(description = "默认值；modifiable=0时必填")
    private String defaultValue;

    @Schema(description = "是否可修改(1: 可改，0: 不可改;不可修改时,仅可查看")
    private Integer modifiable;

    @Schema(description = "步长")
    private Integer step;

    @Schema(description = "是否隐藏字段")
    private Integer hide;

    @Schema(description = "最小值")
    private Integer min;

    @Schema(description = "最大值(int/long)/最大长度(其他)")
    private Integer max;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "数据版本")
    private Integer ver;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}