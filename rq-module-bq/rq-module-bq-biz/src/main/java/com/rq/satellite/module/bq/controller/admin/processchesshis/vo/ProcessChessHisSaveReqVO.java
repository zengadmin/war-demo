package com.rq.satellite.module.bq.controller.admin.processchesshis.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 推演进程棋子表历史记录新增/修改 Request VO")
@Data
public class ProcessChessHisSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "25282")
    private Long id;
    @Schema(description = "进程棋子Id", example = "174")
    private Long processChessId;
    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "174")
    @NotNull(message = "进程Id不能为空")
    private Long processId;

    @Schema(description = "进程席位 id", requiredMode = Schema.RequiredMode.REQUIRED, example = "32065")
    @NotNull(message = "进程席位 id不能为空")
    private Long processSeatId;

    @Schema(description = "作战级别，zs和zy", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "作战级别，zs和zy不能为空")
    private String mapType;

    @Schema(description = "推演方 blue red", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "推演方 blue red不能为空")
    private String campCode;

    @Schema(description = "回合数", example = "19891")
    private Integer roundId;

    @Schema(description = "棋子类型", example = "2")
    private String chessType;

    @Schema(description = "不同属性字段json【实时数据】")
    private String data;

    @Schema(description = "棋子名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "棋子名称不能为空")
    private String chessName;

    @Schema(description = "经度")
    private String lon;

    @Schema(description = "纬度")
    private String lat;

    @Schema(description = "级别")
    private Integer lv;

    @Schema(description = "高")
    private String z;

    @Schema(description = "是否部署", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否部署不能为空")
    private Integer isDeploy;

    @Schema(description = "状态:隐蔽 埋伏 机动 默认 未行动", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "状态:隐蔽 埋伏 机动 默认 未行动不能为空")
    private String status;

    @Schema(description = "压制状态 0未压制  1压制 默认0", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "压制状态 0未压制  1压制 默认0不能为空")
    private Integer specialStatus;

    @Schema(description = "死亡状态 0 未死亡 1死亡 默认0", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "死亡状态 0 未死亡 1死亡 默认0不能为空")
    private Integer deathStatus;

    @Schema(description = "六角格id", example = "23238")
    private String hexId;

    @Schema(description = "六角格数据 json")
    private String hexData;

    @Schema(description = "图片地址", example = "https://www.qworldmap.com")
    private String picUrl;

    @Schema(description = "远程炮兵打击回合编号")
    private Integer rangeRoundNumber;

    @Schema(description = "轰炸回合编号")
    private Integer bombingRoundNumber;

}