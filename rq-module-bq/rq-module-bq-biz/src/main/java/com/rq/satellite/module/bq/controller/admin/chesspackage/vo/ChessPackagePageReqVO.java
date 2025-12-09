package com.rq.satellite.module.bq.controller.admin.chesspackage.vo;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 棋子包分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ChessPackagePageReqVO extends PageParam {

    @Schema(description = "棋子包名称", example = "王五")
    private String name;

    @Schema(description = "详情", example = "随便")
    private String description;

    @Schema(description = "类型：zs：战术、zy：战役", example = "zs")
    private String mapType;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "数据版本")
    private Integer ver;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}