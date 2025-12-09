package com.rq.satellite.module.bq.controller.admin.process.vo.chess;

import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 推演进程棋子新增/修改 Request VO")
@Data
public class ProcessChessSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "2821")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10366")
    @NotNull(message = "进程Id不能为空")
    private Long processId;

    @Schema(description = "进程席位Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "32532")
    private Long processSeatId;

    @Schema(description = "阵营类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "阵营类型不能为空")
    private String campCode;

    @Schema(description = "国家Id", example = "11407")
    private Integer countryId;

    @Schema(description = "想定棋子id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13126")
    @NotNull(message = "想定棋子id不能为空")
    private Long scenarioChessId;

    @Schema(description = "棋子Id", example = "5508")
    private Long chessId;

    @Schema(description = "棋子模板Id", example = "7804")
    private Long chessTemplateId;

    @Schema(description = "棋子名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @NotEmpty(message = "棋子名称不能为空")
    private String chessName;

    @Schema(description = "单位类型（海 陆 天 空）", example = "2")
    private String unitType;

    @Schema(description = "剪影图片", requiredMode = Schema.RequiredMode.REQUIRED, example = "16777")
    @NotNull(message = "剪影图片不能为空")
    private String attachment;

    @Schema(description = "父节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "25551")
    @NotNull(message = "父节点ID不能为空")
    private Long parentId;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "级别")
    private Integer lv;

    @Schema(description = "经度")
    private String lon;

    @Schema(description = "纬度")
    private String lat;

    @Schema(description = "高")
    private String z;

    @Schema(description = "是否部署", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否部署不能为空")
    private Integer isDeploy;

    @Schema(description = "棋子来源（1:兵力调整添加，其他则为想定来源）")
    private Integer source;

    @Schema(description = "关联指令ID 逗号分隔")
    private String commandIds;

    @Schema(description = "棋子类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "步兵")
    @NotNull(message = "棋子类型不能为空")
    private String chessType;

    @Schema(description = "不同属性字段json")
    private ChessEntityVO data;

    @Schema(description = "操作人Id", example = "23742")
    private Integer opId;

    @Schema(description = "棋子状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "未行动")
    @NotNull(message = "状态不能为空")
    private String status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "数据版本不能为空")
    private Integer ver;

    @Schema(description = "作战类别", example = "1")
    private String fightType;

    @Schema(description = "六角格id", example = "17799")
    private String hexId;

    @Schema(description = "图片地址", example = "https://www.qworldmap.com")
    private String picUrl;

    @Schema(description = "作战级别，zs和zy", example = "zs")
    private String mapType;

    @Schema(description = "压制状态 0未压制  1压制", example = "1")
    private Integer specialStatus;

    @Schema(description = "死亡状态 0未死亡 1死亡", example = "1")
    private Integer deathStatus ;
}