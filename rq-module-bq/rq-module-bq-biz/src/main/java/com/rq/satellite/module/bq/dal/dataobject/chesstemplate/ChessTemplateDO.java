package com.rq.satellite.module.bq.dal.dataobject.chesstemplate;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 棋子模板 DO
 *
 * @author admin
 */
@TableName("bd_chess_template")
@KeySequence("bd_chess_template_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChessTemplateDO extends BaseDO {

    /**
     * [Id]
     */
    @TableId
    private Long id;
    /**
     * 模型id
     */
    private String modelCode;
    /**
     * 棋子名
     */
    private String name;
    /**
     * 状态
     */
    private Integer status;

    /**
     * 地图类型 zy zs
     */
    private String mapType;
    /**
     * 国家id
     */
    private Integer countryId;
    /**
     * 数据版本
     */
    private Integer ver;

}