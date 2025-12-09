package com.rq.satellite.module.bq.controller.admin.scenario.vo.camp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 想定阵营 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ScenarioCampRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "9215")
    private Long id;

    @Schema(description = "想定Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "30915")
    private Long scenarioId;

    @Schema(description = "棋子编程id", requiredMode = Schema.RequiredMode.REQUIRED, example = "30915")
    private Long chessOrganizeId;

    @Schema(description = "图外棋子编程id",  example = "30915")
    private Long outChessOrganizeId;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String mapType;

    @Schema(description = "图上棋子编程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String name;

    @Schema(description = "图外棋子编程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String outName;


    @Schema(description = "标识颜色", requiredMode = Schema.RequiredMode.REQUIRED)
    private String color;

    @Schema(description = "阵营code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "国家名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String countryName;

    @Schema(description = "国家id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer countryId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}