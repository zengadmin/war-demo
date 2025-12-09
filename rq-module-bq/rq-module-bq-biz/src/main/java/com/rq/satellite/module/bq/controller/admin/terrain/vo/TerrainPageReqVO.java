package com.rq.satellite.module.bq.controller.admin.terrain.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 地形设置分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class TerrainPageReqVO extends PageParam {

    @Schema(description = "地形")
    private String terrain;

    @Schema(description = "地形code")
    private String terrainCode;

    @Schema(description = "地图类型")
    private String mapType;

    @Schema(description = "填充颜色")
    private String color;

    @Schema(description = "绘制方式")
    private String renderMethod;

    @Schema(description = "高程设置")
    private Double elevation;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}