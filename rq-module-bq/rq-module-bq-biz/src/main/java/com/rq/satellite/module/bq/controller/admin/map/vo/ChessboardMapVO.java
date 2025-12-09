package com.rq.satellite.module.bq.controller.admin.map.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;


/**
 * 棋盘地图VO对象
 *
 * @author admin
 * @date 2025-09-16
 */
@Data
public class ChessboardMapVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 地图类型
     */
    private String mapType;

    /**
     * 地图
     */
    private List<Map<String, Object>> map;

    /**
     * 地图设置
     */
    private List<Map<String, Object>> mapSetting;

    /**
     * 地图
     */
    private List<Double> mapCenter;

    /**
     * 地图宽度
     */
    private Double mapWidth;

    /**
     * 地图高度
     */
    private Double mapHeight;

    /**
     * 图片
     */
    private String image;

    /**
     * 图片名称
     */
    private String imageName;

    /**
     * workspace
     */
    private String workspace;

    /**
     * workspace
     */
    private String layer;

    /**
     * 地图边长
     */
    private Double sideLength;

    /**
     * 左上地图纬度
     */
    private Double leftLat;

    /**
     * 左上地图经度
     */
    private Double leftLng;

    /**
     * 右上地图纬度
     */
    private Double rightLat;

    /**
     * 右上地图经度
     */
    private Double rightLng;

    /**
     * 备注
     */
    private String remark;

}
