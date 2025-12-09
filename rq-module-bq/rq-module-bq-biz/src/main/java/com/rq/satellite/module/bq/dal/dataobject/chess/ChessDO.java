package com.rq.satellite.module.bq.dal.dataobject.chess;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 棋子 DO
 *
 * @author 睿淇科技
 */
@TableName("bd_chess")
@KeySequence("bd_chess_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChessDO extends BaseDO {

    /**
     * [Id]
     */
    @TableId
    private Long id;
    /**
     * 模板 id
     */
    private Long chessTemplateId;
    /**
     * 类型 zs zy
     */
    private String mapType;
    /**
     * 阵营 红蓝方
     */
    private String campCode;
    /**
     * 国家ID
     */
    private Integer countryId;
    /**
     * 模型id
     */
    private String modelCode;
    /**
     * 棋子名
     */
    private String name;
    /**
     * 棋子描述
     */
    private String remark;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}