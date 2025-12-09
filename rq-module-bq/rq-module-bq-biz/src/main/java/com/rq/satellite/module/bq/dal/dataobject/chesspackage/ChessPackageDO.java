package com.rq.satellite.module.bq.dal.dataobject.chesspackage;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 棋子包 DO
 *
 * @author 睿淇科技
 */
@TableName("bd_chess_package")
@KeySequence("bd_chess_package_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChessPackageDO extends BaseDO {

    /**
     * id
     */
    @TableId
    private Long id;
    /**
     * 红方棋子编程id
     */
    private Long redOrganizeId;
    /**
     * 蓝方棋子编成 id
     */
    private Long blueOrganizeId;
    /**
     * 红方图外棋子编成 id
     */
    private Long redOutOrganizeId;
    /**
     * 蓝方图外棋子编成 id
     */
    private Long blueOutOrganizeId;
    /**
     * 棋子包名称
     */
    private String name;
    /**
     * 详情
     */
    private String description;
    /**
     * 类型：zs：战术、zy：战役
     */
    private String mapType;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}