package com.rq.satellite.module.bq.controller.admin.scenario.vo.seat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;

@Schema(description = "管理后台 - 想定席位可控棋子新增/修改 Request VO")
@Data
public class ScenarioSeatChessSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "8882")
    private Long id;

    @Schema(description = "类型，zs和zy", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "类型不能为空")
    private String mapType;

    @Schema(description = "席位Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "24460")
    @NotNull(message = "席位Id不能为空")
    private Long seatId;

    @Schema(description = "想定id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13952")
    @NotNull(message = "想定id不能为空")
    private Long scenarioId;

    @Schema(description = "棋子id", requiredMode = Schema.RequiredMode.REQUIRED, example = "18216")
    @NotNull(message = "棋子id不能为空")
    private Long scenarioChessId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

}