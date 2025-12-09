package com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 推演进程统计新增/修改 Request VO")
@Data
public class ProcessReportStatisticsSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "16080")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "11228")
    @NotNull(message = "进程Id不能为空")
    private Long processId;

    @Schema(description = "作战级别zy zs", example = "2")
    private String mapType;

    @Schema(description = "阵营类型 blue red")
    private String campCode;

    @Schema(description = "回合id", example = "26281")
    private String roundId;

    @Schema(description = "命令编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "命令编号不能为空")
    private String cmdCode;

    @Schema(description = "推演棋子id", example = "24394")
    private Long processChessId;

    @Schema(description = "目标推演棋子id", example = "12304")
    private Long targetProcessChessId;

    @Schema(description = "被攻击棋子损失等级")
    private Integer lossLevel;

    @Schema(description = "被攻击棋子是否死亡 ：0未 1死", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "被攻击棋子是否死亡 ：0未 1死不能为空")
    private Integer deathStatus;

    @Schema(description = "扩展字段")
    private String data;

}