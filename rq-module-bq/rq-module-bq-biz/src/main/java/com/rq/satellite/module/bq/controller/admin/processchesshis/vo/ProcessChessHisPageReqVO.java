package com.rq.satellite.module.bq.controller.admin.processchesshis.vo;

import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 推演进程棋子表历史记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProcessChessHisPageReqVO extends PageParam {

    @Schema(description = "processChessId", example = "174")
    private Long id;

    @Schema(description = "进程Id", example = "174")
    private Long processId;

    @Schema(description = "进程棋子Id", example = "174")
    private Long processChessId;

    @Schema(description = "进程席位 id", example = "32065")
    private Long processSeatId;

    @Schema(description = "作战级别，zs和zy", example = "2")
    private String mapType;

    @Schema(description = "推演方 blue red")
    private String campCode;

    @Schema(description = "回合数", example = "19891")
    private Integer roundId;

    @Schema(description = "棋子类型", example = "2")
    private String chessType;

    @Schema(description = "不同属性字段json【实时数据】")
    private ChessEntityVO data;

    @Schema(description = "棋子名称", example = "王五")
    private String chessName;

    @Schema(description = "经度")
    private String lon;

    @Schema(description = "纬度")
    private String lat;

    @Schema(description = "级别")
    private Integer lv;

    @Schema(description = "高")
    private String z;

    @Schema(description = "是否部署")
    private Integer isDeploy;

    @Schema(description = "状态:隐蔽 埋伏 机动 默认 未行动", example = "1")
    private String status;

    @Schema(description = "压制状态 0未压制  1压制 默认0", example = "2")
    private Integer specialStatus;

    @Schema(description = "死亡状态 0 未死亡 1死亡 默认0", example = "1")
    private Integer deathStatus;

    @Schema(description = "六角格id", example = "23238")
    private String hexId;

    @Schema(description = "六角格数据 json")
    private Map<String, Object> hexData;

    @Schema(description = "图片地址", example = "https://www.qworldmap.com")
    private String picUrl;

    @Schema(description = "远程炮兵打击回合编号")
    private Integer rangeRoundNumber;

    @Schema(description = "轰炸回合编号")
    private Integer bombingRoundNumber;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}