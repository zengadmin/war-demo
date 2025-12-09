package com.rq.satellite.module.bq.controller.admin.process.vo.chess;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 推演进程棋子 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessChessRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "2821")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "进程Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10366")
    @ExcelProperty("进程Id")
    private Long processId;

    @Schema(description = "进程席位Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2821")
    @ExcelProperty("进程席位Id")
    private Long processSeatId;

    @Schema(description = "作战级别，zs和zy", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    @ExcelProperty("作战级别，zs和zy")
    private String mapType;

    @Schema(description = "阵营类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("阵营类型")
    private String campCode;

    @Schema(description = "国家Id", example = "11407")
    @ExcelProperty("国家Id")
    private Integer countryId;

    @Schema(description = "想定棋子id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13126")
    @ExcelProperty("想定棋子id")
    private Long scenarioChessId;

    @Schema(description = "棋子Id", example = "5508")
    @ExcelProperty("棋子Id")
    private Long chessId;

    @Schema(description = "棋子模板Id", example = "7804")
    @ExcelProperty("棋子模板Id")
    private Long chessTemplateId;

    @Schema(description = "棋子名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    @ExcelProperty("棋子名称")
    private String chessName;

    @Schema(description = "单位类型（海 陆 天 空）", example = "2")
    @ExcelProperty("单位类型（海 陆 天 空）")
    private String unitType;

    @Schema(description = "剪影图片", requiredMode = Schema.RequiredMode.REQUIRED, example = "16777")
    @ExcelProperty("剪影图片")
    private String attachment;

    @Schema(description = "父节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "25551")
    @ExcelProperty("父节点ID")
    private Long parentId;

    @Schema(description = "排序")
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "级别")
    @ExcelProperty("级别")
    private Integer lv;

    @Schema(description = "经度")
    @ExcelProperty("经度")
    private String lon;

    @Schema(description = "纬度")
    @ExcelProperty("纬度")
    private String lat;

    @Schema(description = "高")
    @ExcelProperty("高")
    private String z;

    @Schema(description = "是否部署", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否部署")
    private Integer isDeploy;

    @Schema(description = "棋子来源（1:兵力调整添加，其他则为想定来源）")
    @ExcelProperty("棋子来源（1:兵力调整添加，其他则为想定来源）")
    private Integer source;

    @Schema(description = "关联指令ID 逗号分隔")
    @ExcelProperty("关联指令ID 逗号分隔")
    private String commandIds;

    @Schema(description = "棋子类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "步兵")
    @ExcelProperty("棋子类型")
    private String chessType;

    @Schema(description = "不同属性字段json")
    @ExcelProperty("不同属性字段json")
    private ChessEntityVO data;

    @Schema(description = "操作人Id", example = "23742")
    @ExcelProperty("操作人Id")
    private Integer opId;

    @Schema(description = "棋子状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "未行动")
    @ExcelProperty("棋子状态")
    private String status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("数据版本")
    private Integer ver;

    @Schema(description = "作战类别", example = "1")
    @ExcelProperty("作战类别")
    private String fightType;

    @Schema(description = "六角格id", example = "17799")
    @ExcelProperty("六角格id")
    private String hexId;

    @Schema(description = "六角格属性")
    private Map<String, Object> hexData;

    @Schema(description = "棋子属性")
    private String chessJson;

    @Schema(description = "图片地址", example = "https://www.qworldmap.com")
    @ExcelProperty("图片地址")
    private String picUrl;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "压制状态 0未压制  1压制", example = "1")
    @ExcelProperty("压制状态")
    private Integer specialStatus;

    @Schema(description = "死亡状态 0未死亡 1死亡", example = "1")
    @ExcelProperty("死亡状态")
    private Integer deathStatus ;

    @Schema(description = "棋子名称属性")
    Map<String, Object> chessNameProps;

    /**
     * zy设备点
     */
    private String zyEquipmentPoint;
}