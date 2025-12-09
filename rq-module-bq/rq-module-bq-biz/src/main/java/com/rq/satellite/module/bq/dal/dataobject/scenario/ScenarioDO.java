package com.rq.satellite.module.bq.dal.dataobject.scenario;

import lombok.*;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 想定 DO
 *
 * @author admin
 */
@TableName("bd_scenario")
@KeySequence("bd_scenario_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 想定名称
     */
    private String name;
    /**
     * 想定(1)/战例(2)
     */
    private Integer type;
    /**
     * zs地图id
     */
    private Long zsMapId;
    /**
     * zy地图id
     */
    private Long zyMapId;
    /**
     * zs评估指标id
     */
    private Long zsAssessmentId;
    /**
     * zy评估指标id
     */
    private Long zyAssessmentId;
    /**
     * 流速比
     */
    private Integer ratio;
    /**
     * 步骤数
     */
    private Integer step;
    /**
     * 想定状态
     */
    private Integer scenarioStatus;
    /**
     * 起始作战时间
     */
    private LocalDateTime startTime;
    /**
     * 结束作战时间（非必填）
     */
    private LocalDateTime endTime;
    /**
     * 背景图片
     */
    private String bgImg;
    /**
     * 物质扩散表（Excel）
     */
    private String matterFile;
    /**
     * 风向
     */
    private String windDirection;
    /**
     * 数据来源id（复制记录）
     */
    private Long sourceId;
    /**
     * 背景描述
     */
    private String remark;
    /**
     * zs棋子包id
     */
    private Long zsChessPackageId;
    /**
     * zy棋子包id
     */
    private Long zyChessPackageId;
    /**
     * 附件列表
     */
    private String attachment;
    /**
     * 红方如图点六角格id
     */
    private String redHexId;
    /**
     * 蓝方入图点六角格id
     */
    private String blueHexId;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

    /**
     * zs fs文件md5
     */
    private  String zsFsFile;

    /**
     * zs fs文件名
     */
    private  String zsFsFileName;

    /**
     * zy fs文件md5
     */
    private  String zyFsFile;

    /**
     * zy fs文件名
     */
    private  String zyFsFileName;

    /**
     * zy设备点
     */
    private  String zyEquipmentPoint;
}