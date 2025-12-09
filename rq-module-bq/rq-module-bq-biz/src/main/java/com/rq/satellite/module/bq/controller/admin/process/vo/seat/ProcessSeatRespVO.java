package com.rq.satellite.module.bq.controller.admin.process.vo.seat;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 推演进程席位 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessSeatRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1944")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "席位名称", example = "王五")
    @ExcelProperty("席位名称")
    private String seatName;

    @Schema(description = "推演进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "29292")
    @ExcelProperty("推演进程Id")
    private Long processId;

    @Schema(description = "想定席位Id（默认为0）", example = "30706")
    @ExcelProperty("想定席位Id（默认为0）")
    private Long scenarioSeatId;

    @Schema(description = "推演进程席位类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    @ExcelProperty("推演进程席位类型")
    private String mapType;

    @Schema(description = "用户id", example = "15728")
    @ExcelProperty("用户id")
    private Long userId;

    @Schema(description = "用户名称", example = "王五")
    @ExcelProperty("用户名称")
    private String userName;

    @Schema(description = "国家Id", example = "15580")
    @ExcelProperty("国家Id")
    private Integer countryId;

    @Schema(description = "所属阵营", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属阵营")
    private String campCode;

    @Schema(description = "席位密码")
    @ExcelProperty("席位密码")
    private String seatPassword;

    @Schema(description = "是否完成任务规划 0：未完成、1：已完成")
    @ExcelProperty("是否完成任务规划 0：未完成、1：已完成")
    private Integer isPlan;

    @Schema(description = "席位角色")
    @ExcelProperty("席位角色")
    private String seatRole;

    @Schema(description = "席位权限")
    @ExcelProperty("席位权限")
    private String seatPower;

    @Schema(description = "席位状态")
    @ExcelProperty("席位状态")
    private String seatState;

    @Schema(description = "操作人Id", example = "24258")
    @ExcelProperty("操作人Id")
    private Integer opId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("数据版本")
    private Integer ver;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}