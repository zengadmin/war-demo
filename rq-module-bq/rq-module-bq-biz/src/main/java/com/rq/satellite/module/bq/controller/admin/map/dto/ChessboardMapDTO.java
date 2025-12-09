package com.rq.satellite.module.bq.controller.admin.map.dto;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.io.Serializable;
import java.util.List;
import java.util.Map;


/**
 * 棋盘地图DTO对象
 *
 * @author admin
 * @date 2025-09-16
 */
@Data
public class ChessboardMapDTO extends PageParam implements Serializable {
    private static final long serialVersionUID = 1L;

    public static interface Insert {
    }
    public static interface Update {
    }


    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "20754")
    @NotNull(message = "主键不能为空", groups = {Update.class})
    @Null(message = "主键必须为空", groups = {Insert.class})
    private Long id;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "名称不能为空", groups = {Insert.class, Update.class})
    private String title;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "地图类型不能为空", groups = {Insert.class, Update.class})
    private String mapType;

    @Schema(description = "地图数据")
    private List<Map<String, Object>> map;

    @Schema(description = "地图设置")
    private List<Map<String, Object>> mapSetting;

    @Schema(description = "地图中心点")
    private List<Double> mapCenter;

    @Schema(description = "地图宽度")
    private Double mapWidth;

    @Schema(description = "地图高度")
    private Double mapHeight;

    @Schema(description = "图片")
    private String image;

    @Schema(description = "图片名称")
    private String imageName;

    @Schema(description = "geoserver的workspace")
    private String workspace;

    @Schema(description = "geoserver的图层")
    private String layer;

    @Schema(description = "地图边长")
    private Double sideLength;

    @Schema(description = "左上地图纬度")
    private Double leftLat;

    @Schema(description = "左上地图经度")
    private Double leftLng;

    @Schema(description = "右上地图纬度")
    private Double rightLat;

    @Schema(description = "右上地图经度")
    private Double rightLng;

    @Schema(description = "备注")
    private String remark;


}
