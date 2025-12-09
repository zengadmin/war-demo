package com.rq.satellite.module.bq.controller.admin.process.vo.seat;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Schema(description = "管理后台 - 推演进程席位分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProcessSeatPageReqVO extends PageParam {

    @Schema(description = "席位名称", example = "王五")
    private String seatName;

    @Schema(description = "推演进程Id", example = "29292")
    private Long processId;

    @Schema(description = "想定席位Id（默认为0）", example = "30706")
    private Long scenarioSeatId;

    @Schema(description = "推演进程席位类型", example = "zs")
    private String mapType;

    @Schema(description = "用户id", example = "15728")
    private Long userId;

    @Schema(description = "国家Id", example = "15580")
    private Integer countryId;

    @Schema(description = "所属阵营")
    private String campCode;

    @Schema(description = "席位密码")
    private String seatPassword;

    @Schema(description = "是否完成任务规划 0：未完成、1：已完成")
    private Integer isPlan;

    @Schema(description = "席位角色")
    private String seatRole;

    @Schema(description = "席位权限")
    private String seatPower;

    @Schema(description = "席位状态")
    private String seatState;

    @Schema(description = "操作人Id", example = "24258")
    private Integer opId;

    @Schema(description = "状态", example = "2")
    private Integer status;
    @Schema(description = "阵营列表")
    private List<String> campCodeList;

}