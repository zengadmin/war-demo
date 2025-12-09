package com.rq.satellite.module.bq.controller.admin.chesstemplate.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 棋子模板分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ChessTemplatePageReqVO extends PageParam {

    @Schema(description = "模型id")
    private String modelCode;

    @Schema(description = "棋子名", example = "芋艿")
    private String name;
    @Schema(description = "地图类型", example = "zs")
    private String mapType;

    @Schema(description = "状态", example = "2")
    private Integer status;

}