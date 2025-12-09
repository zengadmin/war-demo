package com.rq.satellite.module.bq.controller.admin.chessorganize.vo;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 棋子编程分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ChessOrganizePageReqVO extends PageParam {

    @Schema(description = "类型", example = "zs")
    private String mapType;

    @Schema(description = "阵营", example = "红方")
    private String campCode;

    @Schema(description = "所属国家ID", example = "24256")
    private Integer countryId;

    @Schema(description = "国家名称", example = "张三")
    private String countryName;

    @Schema(description = "编程名称", example = "赵六")
    private String name;

    @Schema(description = "编成类型", example = "1")
    private Integer chessOrganizeType;

    @Schema(description = "详情", example = "你说的对")
    private String description;

    @Schema(description = "编程状态", example = "1")
    private Integer organizeStatus;

    @Schema(description = "管理系统版本号")
    private String systemVersion;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "数据版本")
    private Integer ver;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}