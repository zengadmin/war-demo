package com.rq.satellite.module.bq.controller.admin.chessorganize.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 棋子编程关联 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ChessOrganizeRelationRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13760")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "棋子编程Id", example = "1773")
    @ExcelProperty("棋子编程Id")
    private Long chessOrganizeId;

    @Schema(description = "棋子编程类型（1：普通棋子 2：图外棋子）", example = "1")
    @ExcelProperty("棋子编程类型（1：普通棋子 2：图外棋子）")
    private Integer chessOrganizeType;

    @Schema(description = "类型（1：棋子 2：设施）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("类型（1：棋子 2：设施）")
    private Integer type;

    @Schema(description = "父id（c_chess_organize_relation表id）", example = "26290")
    @ExcelProperty("父id（c_chess_organize_relation表id）")
    private Integer parentId;

    @Schema(description = "棋子id", example = "17391")
    @ExcelProperty("棋子id")
    private Long chessId;

    @Schema(description = "配属棋子id", example = "18671")
    @ExcelProperty("配属棋子id")
    private String attachChessId;

    @Schema(description = "国家Id", example = "25798")
    @ExcelProperty("国家Id")
    private Integer countryId;

}