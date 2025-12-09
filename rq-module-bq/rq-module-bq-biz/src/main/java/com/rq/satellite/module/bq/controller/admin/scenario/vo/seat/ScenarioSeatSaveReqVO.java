package com.rq.satellite.module.bq.controller.admin.scenario.vo.seat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 想定席位新增/修改 Request VO")
@Data
public class ScenarioSeatSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "19074")
    private Long id;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
//    @NotEmpty(message = "类型不能为空")
    private String mapType;

    @Schema(description = "席位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
//    @NotEmpty(message = "席位名称不能为空")
    private String seatName;

    @Schema(description = "席位角色")
    private Integer seatRole;

    @Schema(description = "想定Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23332")
//    @NotNull(message = "想定Id不能为空")
    private Long scenarioId;

    @Schema(description = "国家Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15215")
//    @NotNull(message = "国家Id不能为空")
    private Integer countryId;

    @Schema(description = "所属阵营", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "所属阵营不能为空")
    private String campCode;

    @Schema(description = "席位密码")
    private String seatPassword;

    @Schema(description = "席位类型", example = "2")
    private Integer seatType;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

    @Schema(description = "席位棋子树id列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> scenarioChessTreeId;

}