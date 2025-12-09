package com.rq.satellite.module.bq.controller.admin.scenario.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 想定 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ScenarioRespVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "15506")
    @ExcelProperty("主键")
    private Long id;

    @Schema(description = "想定名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("想定名称")
    private String name;

    @Schema(description = "想定(1)/战例(2)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("想定(1)/战例(2)")
    private Integer type;

    @Schema(description = "zs地图id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13000")
    @ExcelProperty("zs地图id")
    private Long zsMapId;

    @Schema(description = "zy地图id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19659")
    @ExcelProperty("zy地图id")
    private Long zyMapId;

    @Schema(description = "zs评估指标id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5284")
    @ExcelProperty("zs评估指标id")
    private Long zsAssessmentId;

    @Schema(description = "zy评估指标id", requiredMode = Schema.RequiredMode.REQUIRED, example = "21260")
    @ExcelProperty("zy评估指标id")
    private Long zyAssessmentId;

    @Schema(description = "流速比")
    @ExcelProperty("流速比")
    private Integer ratio;

    @Schema(description = "步骤数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("步骤数")
    private Integer step;

    @Schema(description = "想定状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("想定状态")
    private Integer scenarioStatus;

    @Schema(description = "起始作战时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("起始作战时间")
    private LocalDateTime startTime;

    @Schema(description = "结束作战时间（非必填）")
    @ExcelProperty("结束作战时间（非必填）")
    private LocalDateTime endTime;

    @Schema(description = "背景图片")
    @ExcelProperty("背景图片")
    private String bgImg;
    @Schema(description = "物质扩散表（Excel）")
    @ExcelProperty("物质扩散表（Excel）")
    private String matterFile;
    @Schema(description = "风向")
    @ExcelProperty("风向")
    private String windDirection;
    @Schema(description = "数据来源id（复制记录）", requiredMode = Schema.RequiredMode.REQUIRED, example = "23179")
    @ExcelProperty("数据来源id（复制记录）")
    private Long sourceId;

    @Schema(description = "背景描述", example = "你说的对")
    @ExcelProperty("背景描述")
    private String remark;

    @Schema(description = "棋子包id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2533")
    @ExcelProperty("棋子包id")
    private Long chessPackageId;

    @Schema(description = "zs棋子包id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2533")
    @ExcelProperty("zs棋子包id")
    private Long zsChessPackageId;

    @Schema(description = "zy棋子包id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2533")
    @ExcelProperty("zy棋子包id")
    private Long zyChessPackageId;

    @Schema(description = "附件列表")
    @ExcelProperty("附件列表")
    private String attachment;

    @Schema(description = "红方如图点六角格id", example = "16928")
    @ExcelProperty("红方如图点六角格id")
    private String redHexId;

    @Schema(description = "蓝方入图点六角格id", example = "5357")
    @ExcelProperty("蓝方入图点六角格id")
    private String blueHexId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;


    private String creator;


//    @Schema(description = "想定阵营列表")
//    private List<ScenarioCampRespVO> scenarioCamps;


    @Schema(description = "zs配置")
    private ScenarioExtraRespVO zsConfig = new ScenarioExtraRespVO();

    @Schema(description = "zy配置")
    private ScenarioExtraRespVO zyConfig = new ScenarioExtraRespVO();


    /**
     * zs fs文件
     */
    @Schema(description = "zs fs文件")
    private  String zsFsFile;

    /**
     * zy fs文件
     */
    @Schema(description = "zy fs文件")
    private  String zyFsFile;


    /**
     * zs fs文件名
     */
    private  String zsFsFileName;

    /**
     * zy fs文件名
     */
    private  String zyFsFileName;



    /**
     * zy设备点
     */
    private  String zyEquipmentPoint;
}