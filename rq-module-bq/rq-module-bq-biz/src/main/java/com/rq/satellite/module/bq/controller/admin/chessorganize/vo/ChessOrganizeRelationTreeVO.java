package com.rq.satellite.module.bq.controller.admin.chessorganize.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.LinkedList;
import java.util.Map;

@Data
public class ChessOrganizeRelationTreeVO {
    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13760")
    private Long id;

    @Schema(description = "棋子编程Id", example = "1773")
    private Long chessOrganizeId;

    @Schema(description = "棋子编程类型（1：普通棋子 2：图外棋子）", example = "1")
    private Integer chessOrganizeType;

    @Schema(description = "类型（1：棋子 2：设施）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer type;

    @Schema(description = "父id", example = "26290")
    private String parentId;

    @Schema(description = "棋子id", example = "17391")
    private Long chessId;

    @Schema(description = "树id", example = "111")
    private String treeId;

    @Schema(description = "棋子属性", example = "chessProps")
    private LinkedList<Map<String, Object>> chessProps;

    @Schema(description = "棋子名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "chessName")
    private String chessName;

    @Schema(description = "棋子名称属性模板code", example = "chessName")
    private String chessModelCode;
}
