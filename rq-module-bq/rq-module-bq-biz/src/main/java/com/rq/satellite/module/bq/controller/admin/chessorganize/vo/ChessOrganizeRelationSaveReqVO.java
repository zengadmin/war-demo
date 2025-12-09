package com.rq.satellite.module.bq.controller.admin.chessorganize.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 棋子编程关联新增/修改 Request VO")
@Data
public class ChessOrganizeRelationSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13760")
    private Long id;

    @Schema(description = "棋子编程Id", example = "1773")
    private Long chessOrganizeId;

    @Schema(description = "棋子编程类型（1：普通棋子 2：图外棋子）", example = "1")
    private Integer chessOrganizeType;

    @Schema(description = "类型（1：棋子 2：设施）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "类型（1：棋子 2：设施）不能为空")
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

}