package com.rq.satellite.module.bq.dal.dataobject.chessdata;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 棋子数据 DO
 *
 * @author 睿淇科技
 */
@TableName("bd_chess_data")
@KeySequence("bd_chess_data_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChessDataDO extends BaseDO {

    /**
     * [Id]
     */
    @TableId
    private Long id;
    /**
     * 对象id
     */
    private Long instanceId;
    /**
     * 模型代码,属性来源于上级,也使用当前模型代码
     */
    private String modelCode;
    /**
     * 属性代码
     */
    private String attributeCode;
    /**
     * 长文本数据
     */
    private String data;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}