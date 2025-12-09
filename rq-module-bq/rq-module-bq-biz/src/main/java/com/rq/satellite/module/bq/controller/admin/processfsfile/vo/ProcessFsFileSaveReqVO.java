package com.rq.satellite.module.bq.controller.admin.processfsfile.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

import javax.validation.constraints.NotEmpty;

@Schema(description = "管理后台 - 进程fs文件新增/修改 Request VO")
@Data
public class ProcessFsFileSaveReqVO {

    @Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED, example = "26597")
    private Long id;

    @Schema(description = "想定id", example = "6319")
    private Long processId;

    @Schema(description = "想定id", example = "20330")
    private Long scenarioId;

    @Schema(description = "地图id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "地图id不能为空")
    private String mapType;

    @Schema(description = "压缩包文件名称", example = "王五")
    private String fileName;

    @Schema(description = "小时数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "小时数不能为空")
    private Double hour;

    @Schema(description = "fs数据")
    private Map<String,Double> fsData;

    @Schema(description = "最小值")
    private Double minValue;

    @Schema(description = "最大值")
    private Double maxValue;

    /**
     * 六角格数据,{小时:{[hexId]:fsValue}}
     */
    @NotEmpty(message = "六角格数据不能为空")
    private Map<Double, Map<String,Double>> hexagonData;
}