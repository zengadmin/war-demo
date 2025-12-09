package com.rq.satellite.module.bq.controller.admin.scenario.vo.seat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 想定席位 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ScenarioSeatRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "19074")
    private Long id;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private String mapType;

    @Schema(description = "席位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String seatName;

    @Schema(description = "席位角色")
    private Integer seatRole;

    @Schema(description = "想定Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23332")
    private Long scenarioId;

    @Schema(description = "国家Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15215")
    private Integer countryId;

    @Schema(description = "所属阵营", requiredMode = Schema.RequiredMode.REQUIRED)
    private String campCode;

    @Schema(description = "席位密码")
    private String seatPassword;

    @Schema(description = "席位类型", example = "2")
    private Integer seatType;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "席位棋子id列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> scenarioChessId;

    @Schema(description = "席位棋子树id列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> scenarioChessTreeId;

}