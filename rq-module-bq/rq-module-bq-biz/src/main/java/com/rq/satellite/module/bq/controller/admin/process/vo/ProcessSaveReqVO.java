package com.rq.satellite.module.bq.controller.admin.process.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 推演进程新增/修改 Request VO")
@Data
public class ProcessSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "30205")
    private Long id;

    @Schema(description = "想定Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1481")
    @NotNull(message = "想定Id不能为空")
    private Long scenarioId;

    @Schema(description = "进程名称", example = "王五")
    private String processName;

    @Schema(description = "推演状态(0：新建，1：等待中，2：进行中，4：暂停，8：已结束)")
    private Integer processState;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "结束方式(AUTO:自动触发，HAND：手动触发，EXCEPTION：异常触发）")
    private String endWay;

    @Schema(description = "进程类型", example = "1")
    private Integer processType;

}