package com.rq.satellite.module.bq.controller.admin.processreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 推演进程战报记录新增/修改 Request VO")
@Data
public class ProcessReportSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "21438")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10199")
    @NotNull(message = "进程Id不能为空")
    private Long processId;

    @Schema(description = " zy zs", example = "2")
    private String mapType;

    @Schema(description = "阵营类型 blue red")
    private String campCode;

    @Schema(description = "回合id", example = "7175")
    private String roundId;

    @Schema(description = "棋子id", example = "16603")
    private Long chessId;

    @Schema(description = "棋子名称", example = "芋艿")
    private String chessName;

    @Schema(description = "棋子图片", example = "https://www.qworldmap.com")
    private String attachmentUrl;

    @Schema(description = "命令编号")
    private String cmdCode;

    @Schema(description = "扩展字段")
    private String data;

    @Schema(description = "战报结果")
    private String reportResult;


}