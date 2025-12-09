package com.rq.satellite.module.bq.controller.admin.chessorganize.vo;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 棋子编程关联分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ChessOrganizeRelationPageReqVO extends PageParam {

    @Schema(description = "棋子编程Id", example = "1773")
    private Long chessOrganizeId;

    @Schema(description = "棋子编程类型（1：普通棋子 2：图外棋子）", example = "1")
    private Integer chessOrganizeType;

    @Schema(description = "类型（1：棋子 2：设施）", example = "2")
    private Integer type;

    @Schema(description = "父id（c_chess_organize_relation表id）", example = "26290")
    private Long parentId;

    @Schema(description = "棋子id", example = "17391")
    private Long chessId;

    @Schema(description = "配属棋子id", example = "18671")
    private String attachChessId;

    @Schema(description = "国家Id", example = "25798")
    private Integer countryId;

    @Schema(description = "状态", example = "2")
    private Integer status;

    @Schema(description = "数据版本")
    private Integer ver;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}