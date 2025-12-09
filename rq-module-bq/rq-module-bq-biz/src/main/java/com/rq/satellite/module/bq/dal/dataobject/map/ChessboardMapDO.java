package com.rq.satellite.module.bq.dal.dataobject.map;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 棋盘地图对象 chessboard_map
 *
 * @author admin
 * @date 2025-09-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "chessboard_map", autoResultMap = true)
public class ChessboardMapDO extends BaseDO {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 地图类型
     */
    @TableField(value = "map_type")
    private String mapType;

    /**
     * 地图
     */
    @TableField(value = "map", typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> map;
    /**
     * 地图
     */
    @TableField(value = "map_setting", typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> mapSetting;

    /**
     * 地图
     */
    @TableField(value = "map_center", typeHandler = JacksonTypeHandler.class)
    private List<Double> mapCenter;

    /**
     * 地图宽度
     */
    @TableField(value = "map_width")
    private Double mapWidth;

    /**
     * 地图高度
     */
    @TableField(value = "map_height")
    private Double mapHeight;

    /**
     * 图片
     */
    @TableField(value = "image")
    private String image;

    /**
     * 图片名称
     */
    @TableField(value = "image_name")
    private String imageName;

    /**
     * workspace
     */
    @TableField(value = "workspace")
    private String workspace;

    /**
     * workspace
     */
    @TableField(value = "layer")
    private String layer;

    /**
     * 地图边长
     */
    @TableField(value = "side_length")
    private Double sideLength;

    /**
     * 左上地图纬度
     */
    @TableField(value = "left_lat")
    private Double leftLat;

    /**
     * 左上地图经度
     */
    @TableField(value = "left_lng")
    private Double leftLng;

    /**
     * 右上地图纬度
     */
    @TableField(value = "right_lat")
    private Double rightLat;

    /**
     * 右上地图经度
     */
    @TableField(value = "right_lng")
    private Double rightLng;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;


}
