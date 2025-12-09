package com.rq.satellite.module.bq.controller.admin.process.vo.chess;

import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 推演进程棋子分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProcessChessPageReqVO extends PageParam {

    @Schema(description = "进程Id", example = "10366")
    private Long processId;

    @Schema(description = "作战级别，zs和zy")
    private String mapType;

    @Schema(description = "推演方")
    private String campCode;

    @Schema(description = "国家Id", example = "11407")
    private Integer countryId;

    @Schema(description = "进程席位ID", example = "32532")
    private Long processSeatId;

    @Schema(description = "想定棋子id", example = "13126")
    private Long scenarioChessId;

    @Schema(description = "棋子Id", example = "5508")
    private Long chessId;

    @Schema(description = "棋子模板Id", example = "7804")
    private Integer chessTemplateId;

    @Schema(description = "棋子名称", example = "李四")
    private String chessName;

    @Schema(description = "单位类型（海 陆 天 空）", example = "2")
    private String unitType;

    @Schema(description = "剪影图片", example = "16777")
    private String attachment;

    @Schema(description = "父节点ID", example = "25551")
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

    @Schema(description = "是否部署")
    private Integer isDeploy;

    @Schema(description = "棋子来源")
    private Integer source;

    @Schema(description = "关联指令ID 逗号分隔")
    private String commandIds;

    @Schema(description = "棋子类型", example = "步兵")
    private String chessType;

    @Schema(description = "不同属性字段json")
    private ChessEntityVO data;

    @Schema(description = "操作人Id", example = "23742")
    private Integer opId;

    @Schema(description = "棋子状态", example = "未行动")
    private String status;

    @Schema(description = "作战类别", example = "1")
    private String fightType;

    @Schema(description = "六角格id", example = "17799")
    private String hexId;

    @Schema(description = "图片地址", example = "https://www.qworldmap.com")
    private String picUrl;

    @Schema(description = "压制状态 0未压制  1压制", example = "1")
    private Integer specialStatus;

    @Schema(description = "死亡状态 0未死亡 1死亡", example = "1")
    private Integer deathStatus ;
}