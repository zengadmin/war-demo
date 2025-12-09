package com.rq.satellite.module.bq.dal.dataobject.scenario;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 想定棋子 DO
 *
 * @author admin
 */
@TableName("bd_scenario_chess")
@KeySequence("bd_scenario_chess_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioChessDO extends BaseDO {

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
     * 想定席位 Id
     */
    private Long scenarioSeatId;
    /**
     * 棋子名称
     */
    private String chessName;
    /**
     * 类型
     *
     */
    private String mapType;
    /**
     * 棋子表id
     */
    private Long chessId;

    /**
     * 棋子树id
     */
    private String treeId;
    /**
     * 棋子树父id
     */
    private String treeParentId;

    /**
     * 棋子类型 1-棋子 2-设施
     */
    private Integer chessType;
    /**
     * 单位类型（海 陆 天 空）
     */
    private String unitType;
    /**
     * 作战类别
     */
    private String fightType;
    /**
     * 剪影图片
     */
    private String attachment;
    /**
     * 图片地址
     */
    private String picUrl;
    /**
     * 阵营类型（行动人员，行动目标）
     */
    private String campCode;
    /**
     * 推演方Id
     */
    private Integer countryId;
    /**
     * 父节点ID
     */
    private Long parentId;
    /**
     * 是否部署（1：是）
     */
    private Integer isDeploy;
    /**
     * 父级code#自己code#
     */
    private String node;
    /**
     * 级别
     */
    private Integer lv;
    /**
     * 经度
     */
    private String lon;
    /**
     * 纬度
     */
    private String lat;
    /**
     * 高
     */
    private String z;
    /**
     * 素材id
     */
    private Long materialId;
    /**
     * 六角格id
     */
    private String hexId;
    /**
     * 棋子模板id
     */
    private Long chessTemplateId;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}