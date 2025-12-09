package com.rq.satellite.module.bq.controller.admin.model.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 模型信息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ModelPageReqVO extends PageParam {

    @Schema(description = "名称", example = "芋艿")
    private String name;

    @Schema(description = "模型代码")
    private String code;

    @Schema(description = "分类类型")
    private String category;

    @Schema(description = "地图类型 zy zs")
    private String mapType;

    @Schema(description = "父类模型代码")
    private String parentCode;

    @Schema(description = "描述", example = "你说的对")
    private String description;

    @Schema(description = "独立建表")
    private Integer alone;

    @Schema(description = "模型实例表")
    private String modelTable;

    @Schema(description = "模型实例属性表")
    private String attributeTable;

    @Schema(description = "是否初始化数据")
    private Integer initialize;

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