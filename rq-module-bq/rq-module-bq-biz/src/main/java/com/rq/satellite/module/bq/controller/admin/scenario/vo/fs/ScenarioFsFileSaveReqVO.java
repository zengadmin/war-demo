package com.rq.satellite.module.bq.controller.admin.scenario.vo.fs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.Map;

@Schema(description = "管理后台 - 想定fs文件新增/修改 Request VO")
@Data
public class ScenarioFsFileSaveReqVO {

    @Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED, example = "22662")
    private Long id;

    @Schema(description = "想定id", example = "23603")
    private Long scenarioId;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    private String mapType;

    @Schema(description = "压缩包文件名称", example = "王五")
    private String fileName;

    @Schema(description = "小时数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double hour;

    @Schema(description = "fs数据")
    private Map<String,Double> fsData;

    /**
     * 六角格数据,{小时:{[hexId]:fsValue}}
     */
    @NotEmpty(message = "六角格数据不能为空")
    private Map<Double, Map<String,Double>> hexagonData;
}