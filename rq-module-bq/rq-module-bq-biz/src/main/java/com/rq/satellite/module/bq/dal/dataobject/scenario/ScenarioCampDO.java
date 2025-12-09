package com.rq.satellite.module.bq.dal.dataobject.scenario;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 想定阵营 DO
 *
 * @author admin
 */
@TableName("bd_scenario_camp")
@KeySequence("bd_scenario_camp_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Deprecated
public class ScenarioCampDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 想定Id
     */
    private Long scenarioId;

    /**
     * 棋子编程id
     */
    private Long chessOrganizeId;

    /**
     * 图外棋子编程id
     */
    private Long outChessOrganizeId;

    /**
     * 类型
     *
     */
    private String mapType;

    /**
     * 图上棋子编程名称
     */
    private String name;
    /**
     * 图外棋子编程名称
     */
    private String outName;
    /**
     * 阵营名称
     */
    private String countryName;
    /**
     * 国家id
     */
    private Integer countryId;
    /**
     * 标识颜色
     */
    private String color;
    /**
     * 阵营code
     */
    private String code;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}