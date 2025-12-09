package com.rq.satellite.module.bq.controller.admin.processtask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 推演进程命令任务新增/修改 Request VO")
@Data
public class ProcessTaskSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "18003")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19955")
    @NotNull(message = "进程Id不能为空")
    private Long processId;

    @Schema(description = "命令code")
    private String cmdCode;

    @Schema(description = "攻击方棋子Id", example = "20747")
    private Long processChessId;

    @Schema(description = "阵营类型红方red;蓝方blue;导演方admin")
    private String campCode;

    @Schema(description = "棋子名称", example = "李四")
    private String chessName;

    @Schema(description = "执行状态 1未执行，2已执行")
    private Integer cmdState;

    @Schema(description = "命令扩展数据")
    private String data;

    @Schema(description = "目标棋子id", example = "11477")
    private Long targetChessId;

    @Schema(description = "目标位置hexId", example = "29572")
    private String targetHexId;

    @Schema(description = "命令作战开始时间")
    private LocalDateTime startFightTime;

    @Schema(description = "命令作战结束时间")
    private LocalDateTime endFightTime;

    @Schema(description = "命令持续时间单位秒")
    private Long continueTime;

    @Schema(description = "裁决命令作战结束时间")
    private LocalDateTime adjEndFightTime;

    @Schema(description = "行动手段的策略", example = "3520")
    private String processStrategy;

    @Schema(description = "策略值")
    private String estimateData;

    @Schema(description = "命令类型）", example = "2")
    private String taskType;

}