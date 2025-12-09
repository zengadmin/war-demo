package com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 推演进程统计 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessReportStatisticsRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "16080")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "11228")
    @ExcelProperty("进程Id")
    private Long processId;

    @Schema(description = "作战级别zy zs", example = "2")
    @ExcelProperty("作战级别zy zs")
    private String mapType;

    @Schema(description = "阵营类型 blue red")
    @ExcelProperty("阵营类型 blue red")
    private String campCode;

    @Schema(description = "回合id", example = "26281")
    @ExcelProperty("回合id")
    private String roundId;

    @Schema(description = "命令编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("命令编号")
    private String cmdCode;

    @Schema(description = "推演棋子id", example = "24394")
    @ExcelProperty("推演棋子id")
    private Long processChessId;

    @Schema(description = "目标推演棋子id", example = "12304")
    @ExcelProperty("目标推演棋子id")
    private Long targetProcessChessId;

    @Schema(description = "被攻击棋子损失等级")
    @ExcelProperty("被攻击棋子损失等级")
    private Integer lossLevel;

    @Schema(description = "被攻击棋子是否死亡 ：0未 1死", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("被攻击棋子是否死亡 ：0未 1死")
    private Integer deathStatus;

    @Schema(description = "扩展字段")
    @ExcelProperty("扩展字段")
    private String data;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}