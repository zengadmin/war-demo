package com.rq.satellite.module.bq.controller.admin.scenario.vo.seat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 想定席位可控棋子 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ScenarioSeatChessRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "8882")
    private Long id;

    @Schema(description = "类型，zs和zy", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String mapType;

    @Schema(description = "席位Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "24460")
    private Long seatId;

    @Schema(description = "想定id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13952")
    private Long scenarioId;

    @Schema(description = "棋子id", requiredMode = Schema.RequiredMode.REQUIRED, example = "18216")
    private Long scenarioChessId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}