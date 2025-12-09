package com.rq.satellite.module.bq.controller.admin.process.vo;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 推演进程分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProcessPageReqVO extends PageParam {

    @Schema(description = "想定Id", example = "1481")
    private Long scenarioId;

    @Schema(description = "进程名称", example = "王五")
    private String processName;

    @Schema(description = "推演状态(0：新建，1：等待中，2：进行中，4：暂停，8：已结束)")
    private Integer processState;

    @Schema(description = "结束方式(AUTO:自动触发，HAND：手动触发，EXCEPTION：异常触发）")
    private String endWay;

    @Schema(description = "进程类型", example = "1")
    private Integer processType;

}