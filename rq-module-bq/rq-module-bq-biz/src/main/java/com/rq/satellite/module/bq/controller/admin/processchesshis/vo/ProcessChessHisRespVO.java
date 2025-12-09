package com.rq.satellite.module.bq.controller.admin.processchesshis.vo;

import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 推演进程棋子表历史记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessChessHisRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "25282")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "174")
    @ExcelProperty("进程Id")
    private Long processId;
    @Schema(description = "进程棋子Id", example = "174")
    @ExcelProperty("进程棋子Id")
    private Long processChessId;
    @Schema(description = "进程席位 id", requiredMode = Schema.RequiredMode.REQUIRED, example = "32065")
    @ExcelProperty("进程席位 id")
    private Long processSeatId;

    @Schema(description = "作战级别，zs和zy", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("作战级别，zs和zy")
    private String mapType;

    @Schema(description = "推演方 blue red", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("推演方 blue red")
    private String campCode;

    @Schema(description = "回合数", example = "19891")
    @ExcelProperty("回合数")
    private Integer roundId;

    @Schema(description = "棋子类型", example = "2")
    @ExcelProperty("棋子类型")
    private String chessType;

    @Schema(description = "不同属性字段json【实时数据】")
    @ExcelProperty("不同属性字段json【实时数据】")
    private ChessEntityVO data;

    @Schema(description = "棋子名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("棋子名称")
    private String chessName;

    @Schema(description = "经度")
    @ExcelProperty("经度")
    private String lon;

    @Schema(description = "纬度")
    @ExcelProperty("纬度")
    private String lat;

    @Schema(description = "级别")
    @ExcelProperty("级别")
    private Integer lv;

    @Schema(description = "高")
    @ExcelProperty("高")
    private String z;

    @Schema(description = "是否部署", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否部署")
    private Integer isDeploy;

    @Schema(description = "状态:隐蔽 埋伏 机动 默认 未行动", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态:隐蔽 埋伏 机动 默认 未行动")
    private String status;

    @Schema(description = "压制状态 0未压制  1压制 默认0", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("压制状态 0未压制  1压制 默认0")
    private Integer specialStatus;

    @Schema(description = "死亡状态 0 未死亡 1死亡 默认0", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("死亡状态 0 未死亡 1死亡 默认0")
    private Integer deathStatus;

    @Schema(description = "六角格id", example = "23238")
    @ExcelProperty("六角格id")
    private String hexId;

    @Schema(description = "六角格数据 json")
    @ExcelProperty("六角格数据 json")
    private Map<String, Object> hexData;

    @Schema(description = "图片地址", example = "https://www.qworldmap.com")
    @ExcelProperty("图片地址")
    private String picUrl;

    @Schema(description = "远程炮兵打击回合编号")
    @ExcelProperty("远程炮兵打击回合编号")
    private Integer rangeRoundNumber;

    @Schema(description = "轰炸回合编号")
    @ExcelProperty("轰炸回合编号")
    private Integer bombingRoundNumber;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}