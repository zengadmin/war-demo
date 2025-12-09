package com.rq.satellite.module.bq.controller.admin.processreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 推演进程战报记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessReportRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "21438")
    @ExcelProperty("主键")
    private Integer id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10199")
    @ExcelProperty("进程Id")
    private Integer processId;

    @Schema(description = " zy zs", example = "2")
    @ExcelProperty(" zy zs")
    private String mapType;

    @Schema(description = "阵营类型 blue red")
    @ExcelProperty("阵营类型 blue red")
    private String campCode;

    @Schema(description = "回合id", example = "7175")
    @ExcelProperty("回合id")
    private String roundId;

    @Schema(description = "棋子id", example = "16603")
    @ExcelProperty("棋子id")
    private Long chessId;

    @Schema(description = "棋子名称", example = "芋艿")
    @ExcelProperty("棋子名称")
    private String chessName;

    @Schema(description = "棋子图片", example = "https://www.qworldmap.com")
    @ExcelProperty("棋子图片")
    private String attachmentUrl;

    @Schema(description = "命令编号")
    @ExcelProperty("命令编号")
    private String cmdCode;

    @Schema(description = "扩展字段")
    @ExcelProperty("扩展字段")
    private String data;

    @Schema(description = "战报结果")
    @ExcelProperty("战报结果")
    private String reportResult;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}