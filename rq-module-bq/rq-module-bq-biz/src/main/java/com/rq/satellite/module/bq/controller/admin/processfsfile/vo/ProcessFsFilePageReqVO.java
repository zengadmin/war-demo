package com.rq.satellite.module.bq.controller.admin.processfsfile.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 进程fs文件分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProcessFsFilePageReqVO extends PageParam {

    @Schema(description = "想定id", example = "6319")
    private Long processId;

    @Schema(description = "想定id", example = "20330")
    private Long scenarioId;

    @Schema(description = "地图id", example = "1")
    private String mapType;

    @Schema(description = "压缩包文件名称", example = "王五")
    private String fileName;

    @Schema(description = "小时数")
    private Double hour;

    @Schema(description = "最小值")
    private Double minValue;

    @Schema(description = "最大值")
    private Double maxValue;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}