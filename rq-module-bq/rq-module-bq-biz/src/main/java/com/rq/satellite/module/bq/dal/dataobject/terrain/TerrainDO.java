package com.rq.satellite.module.bq.dal.dataobject.terrain;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 地形设置 DO
 *
 * @author admin
 */
@TableName("bd_terrain")
@KeySequence("bd_terrain_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TerrainDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 地形
     */
    private String terrain;

    /**
     * 地形code
     */
    private String terrainCode;

    /**
     * 地图类型
     */
    private String mapType;

    /**
     * 填充颜色
     */
    private String color;
    /**
     * 绘制方式
     */
    private String renderMethod;
    /**
     * 高程设置
     */
    private Double elevation;
    /**
     * 排序
     */
    private Integer sort;

}