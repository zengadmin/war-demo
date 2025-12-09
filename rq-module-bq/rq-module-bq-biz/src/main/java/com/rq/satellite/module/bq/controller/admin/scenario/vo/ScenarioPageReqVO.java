package com.rq.satellite.module.bq.controller.admin.scenario.vo;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 想定分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ScenarioPageReqVO extends PageParam {

    @Schema(description = "想定名称", example = "赵六")
    private String name;

    @Schema(description = "想定(1)/战例(2)", example = "1")
    private Integer type;

    @Schema(description = "zs地图id", example = "13000")
    private Long zsMapId;

    @Schema(description = "zy地图id", example = "19659")
    private Long zyMapId;

    @Schema(description = "想定状态", example = "2")
    private Integer scenarioStatus;

    @Schema(description = "起始作战时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] startTime;

    @Schema(description = "数据来源id（复制记录）", example = "23179")
    private Long sourceId;

    @Schema(description = "zs棋子包id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2533")
    private Long zsChessPackageId;

    @Schema(description = "zy棋子包id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2533")
    private Long zyChessPackageId;

    @Schema(description = "附件列表")
    private String attachment;

    @Schema(description = "红方如图点六角格id", example = "16928")
    private String redHexId;

    @Schema(description = "蓝方入图点六角格id", example = "5357")
    private String blueHexId;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "创建人")
    private String creator;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "背景图片")
    private String bgImg;
    @Schema(description = "物质扩散表（Excel）")
    private String matterFile;
    @Schema(description = "风向")
    private String windDirection;
    @Schema(description = "背景描述", example = "你说的对")
    private String remark;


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