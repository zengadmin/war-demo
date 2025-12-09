package com.rq.satellite.module.bq.dal.dataobject.chessorganize;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 棋子编程 DO
 *
 * @author 睿淇科技
 */
@TableName("bd_chess_organize")
@KeySequence("bd_chess_organize_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChessOrganizeDO extends BaseDO {

    /**
     * id
     */
    @TableId
    private Long id;
    /**
     * 类型 zs zy
     */
    private String mapType;
    /**
     * 阵营 红蓝方
     */
    private String campCode;
    /**
     * 所属国家ID
     */
    private Integer countryId;
    /**
     * 国家名称
     */
    private String countryName;
    /**
     * 编程名称
     */
    private String name;
    /**
     * 编成类型 1: 普通棋子 2：图外棋子
     */
    private Integer chessOrganizeType;
    /**
     * 详情
     */
    private String description;
    /**
     * 编程状态
     */
    private Integer organizeStatus;
    /**
     * 管理系统版本号
     */
    private String systemVersion;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}