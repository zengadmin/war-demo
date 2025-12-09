package com.rq.satellite.module.bq.controller.admin.chesspackage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 棋子包新增/修改 Request VO")
@Data
public class ChessPackageSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    private Long id;

    @Schema(description = "红方棋子编成id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    @NotNull(message = "红方棋子编成id不能为空")
    private Long redOrganizeId;

    @Schema(description = "蓝方棋子编成id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    @NotNull(message = "蓝方棋子编成id不能为空")
    private Long blueOrganizeId;

    @Schema(description = "红方图外棋子编成 id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    private Long redOutOrganizeId;

    @Schema(description = "蓝方图外棋子编成 id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    private Long blueOutOrganizeId;

    @Schema(description = "棋子包名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "棋子包名称不能为空")
    private String name;

    @Schema(description = "详情", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    @NotEmpty(message = "详情不能为空")
    private String description;

    @Schema(description = "类型：zs：战术、zy：战役", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "类型：zs：战术、zy：战役不能为空")
    private String mapType;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "数据版本")
    private Integer ver;

}