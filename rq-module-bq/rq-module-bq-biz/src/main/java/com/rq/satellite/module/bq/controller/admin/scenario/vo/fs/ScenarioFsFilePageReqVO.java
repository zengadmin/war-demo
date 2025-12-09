package com.rq.satellite.module.bq.controller.admin.scenario.vo.fs;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 想定fs文件分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ScenarioFsFilePageReqVO extends PageParam {

    @Schema(description = "想定id", example = "23603")
    private Long scenarioId;

    @Schema(description = "地图类型", example = "zs")
    private String mapType;

    @Schema(description = "压缩包文件名称", example = "王五")
    private String fileName;

    @Schema(description = "小时数")
    private Double hour;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}