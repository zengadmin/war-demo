package com.rq.satellite.module.bq.controller.admin.scenario.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 想定新增/修改 Request VO")
@Data
public class ScenarioSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "15506")
    private Long id;

    @Schema(description = "想定名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "想定名称不能为空")
    private String name;

    @Schema(description = "想定(1)/战例(2)", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;


    @Schema(description = "zs地图id", requiredMode = Schema.RequiredMode.REQUIRED, example = "13000")
    @NotNull(message = "zs地图不能为空")
    private Long zsMapId;

    @Schema(description = "zy地图id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19659")
    @NotNull(message = "zy地图不能为空")
    private Long zyMapId;

    @Schema(description = "zs评估指标id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5284")
    private Long zsAssessmentId;

    @Schema(description = "zy评估指标id", requiredMode = Schema.RequiredMode.REQUIRED, example = "21260")
    private Long zyAssessmentId;

    @Schema(description = "流速比")
    private Integer ratio;

    @Schema(description = "步骤数", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "步骤数不能为空")
    private Integer step;

    @Schema(description = "想定状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer scenarioStatus;

    @Schema(description = "起始作战时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "起始作战时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class) // 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class) // 序列化
    private LocalDateTime startTime;

    @Schema(description = "结束作战时间（非必填）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class) // 反序列化
    @JsonSerialize(using = LocalDateTimeSerializer.class) // 序列化
    private LocalDateTime endTime;

    @Schema(description = "背景图片")
    private String bgImg;
    @Schema(description = "物质扩散表（Excel）")
    private String matterFile;
    @Schema(description = "风向")
    private String windDirection;

    @Schema(description = "数据来源id（复制记录）", requiredMode = Schema.RequiredMode.REQUIRED, example = "23179")
    private Long sourceId;

    @Schema(description = "背景描述", example = "你说的对")
    private String remark;

    @Schema(description = "zs棋子包id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2533")
    @NotNull(message = "zs棋子包id不能为空")
    private Long zsChessPackageId;

    @Schema(description = "zy棋子包id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2533")
    @NotNull(message = "zy棋子包id不能为空")
    private Long zyChessPackageId;

    @Schema(description = "附件列表")
    private String attachment;

    @Schema(description = "红方如图点六角格id", example = "16928")
    private String redHexId;

    @Schema(description = "蓝方入图点六角格id", example = "5357")
    private String blueHexId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

    @Schema(description = "zs配置", implementation = ScenarioExtraSaveReqVO.class, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "zs配置不能为空")
    private ScenarioExtraSaveReqVO zsConfig;

    @Schema(description = "zy配置", implementation = ScenarioExtraSaveReqVO.class, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "zy配置不能为空")
    private ScenarioExtraSaveReqVO zyConfig;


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
     * zs六角格数据,{小时:{[hexId]:fsValue}}
     */
    private Map<Double, Map<String,Double>> zsHexagonData;

    /**
     * 是否更新zs fs文件
     */
    private Boolean zsFsFileUpdate;

    /**
     * zy六角格数据,{小时:{[hexId]:fsValue}}
     */
    private Map<Double, Map<String,Double>> zyHexagonData;

    /**
     * 是否更新zy fs文件
     */
    private Boolean zyFsFileUpdate;



    /**
     * zy设备点
     */
    private  String zyEquipmentPoint;


}