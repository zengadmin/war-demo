package com.rq.satellite.module.bq.controller.admin.scenario.vo.camp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;

@Schema(description = "管理后台 - 想定阵营新增/修改 Request VO")
@Data
public class ScenarioCampSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "9215")
    private Long id;

    @Schema(description = "想定Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "30915")
//    @NotNull(message = "想定Id不能为空")
    private Long scenarioId;

    @Schema(description = "棋子编程id", requiredMode = Schema.RequiredMode.REQUIRED, example = "30915")
    @NotNull(message = "推演方棋子编程id不能为空")
    private Long chessOrganizeId;

    @Schema(description = "图外棋子编程id",  example = "30915")
    private Long outChessOrganizeId;

    @Schema(description = "图上棋子编程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String name;

    @Schema(description = "图外棋子编程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String outName;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
//    @NotEmpty(message = "地图类型不能为空")
    private String mapType;

    @Schema(description = "标识颜色", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "标识颜色不能为空")
    private String color;

    @Schema(description = "阵营code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "阵营code不能为空")
    private String code;
    /**
     * 国家名称
     */
    @Schema(description = "国家名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String countryName;
    /**
     * 国家id
     */
    @Schema(description = "国家id", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotNull(message = "国家id不能为空")
    private Integer countryId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

}