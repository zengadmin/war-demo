package com.rq.satellite.module.bq.controller.admin.process.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 推演进程 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "30205")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "想定Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1481")
    @ExcelProperty("想定Id")
    private Long scenarioId;

    @Schema(description = "战术地图Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1481")
    @ExcelProperty("战术地图")
    private Long zsMapId;
    @Schema(description = "战役地图Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1481")
    @ExcelProperty("战役地图")
    private Long zyMapId;

    @Schema(description = "进程名称", example = "王五")
    @ExcelProperty("进程名称")
    private String processName;

    @Schema(description = "推演状态(0：新建，1：等待中，2：进行中，4：暂停，8：已结束)")
    @ExcelProperty("推演状态(0：新建，1：等待中，2：进行中，4：暂停，8：已结束)")
    private Integer processState;

    @Schema(description = "步骤数")
    @ExcelProperty("步骤数")
    private Integer step;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @ExcelProperty("结束时间")
    private LocalDateTime endTime;

    @Schema(description = "父进程id", requiredMode = Schema.RequiredMode.REQUIRED, example = "11270")
    @ExcelProperty("父进程id")
    private Long parentId;

    @Schema(description = "父进程时间")
    @ExcelProperty("父进程时间")
    private LocalDate parentTime;

    @Schema(description = "结束方式(AUTO:自动触发，HAND：手动触发，EXCEPTION：异常触发）")
    @ExcelProperty("结束方式(AUTO:自动触发，HAND：手动触发，EXCEPTION：异常触发）")
    private String endWay;

    @Schema(description = "进程类型", example = "1")
    @ExcelProperty("进程类型")
    private Integer processType;

    @Schema(description = "席位类型（1：一对一；2：多对多）", example = "1")
    @ExcelProperty("席位类型（1：一对一；2：多对多）")
    private Integer seatType;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    private Long zsFsFileId;
    private Long zyFsFileId;

    /**
     * zs fs文件md5
     */
    private  String zsFsFile;


    /**
     * zy fs文件md5
     */
    private  String zyFsFile;


    private  String creator;

    /**设施损坏回合数*/
    private Integer facilityLossStartRound;
    /**设施损坏等级*/
    private Integer facilityLossLevel;
    /**设施损坏六角格Id*/
    private String facilityLossHexId;
}