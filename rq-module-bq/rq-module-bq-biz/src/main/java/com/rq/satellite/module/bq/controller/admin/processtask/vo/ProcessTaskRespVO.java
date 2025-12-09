package com.rq.satellite.module.bq.controller.admin.processtask.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 推演进程命令任务 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessTaskRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "18003")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19955")
    @ExcelProperty("进程Id")
    private Long processId;

    @Schema(description = "命令code")
    @ExcelProperty("命令code")
    private String cmdCode;

    @Schema(description = "攻击方棋子Id", example = "20747")
    @ExcelProperty("攻击方棋子Id")
    private Long processChessId;

    @Schema(description = "阵营类型红方red;蓝方blue;导演方admin")
    @ExcelProperty("阵营类型红方red;蓝方blue;导演方admin")
    private String campCode;

    @Schema(description = "棋子名称", example = "李四")
    @ExcelProperty("棋子名称")
    private String chessName;

    @Schema(description = "执行状态 1未执行，2已执行")
    @ExcelProperty("执行状态 1未执行，2已执行")
    private Integer cmdState;

    @Schema(description = "命令扩展数据")
    @ExcelProperty("命令扩展数据")
    private String data;

    @Schema(description = "目标棋子id", example = "11477")
    @ExcelProperty("目标棋子id")
    private Long targetChessId;

    @Schema(description = "目标位置hexId", example = "29572")
    @ExcelProperty("目标位置hexId")
    private String targetHexId;

    @Schema(description = "命令作战开始时间")
    @ExcelProperty("命令作战开始时间")
    private LocalDateTime startFightTime;

    @Schema(description = "命令作战结束时间")
    @ExcelProperty("命令作战结束时间")
    private LocalDateTime endFightTime;

    @Schema(description = "命令持续时间单位秒")
    @ExcelProperty("命令持续时间单位秒")
    private Long continueTime;

    @Schema(description = "裁决命令作战结束时间")
    @ExcelProperty("裁决命令作战结束时间")
    private LocalDateTime adjEndFightTime;

    @Schema(description = "行动手段的策略", example = "3520")
    @ExcelProperty("行动手段的策略")
    private String processStrategy;

    @Schema(description = "策略值")
    @ExcelProperty("策略值")
    private String estimateData;

    @Schema(description = "命令类型", example = "2")
    @ExcelProperty("命令类型")
    private String taskType;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}