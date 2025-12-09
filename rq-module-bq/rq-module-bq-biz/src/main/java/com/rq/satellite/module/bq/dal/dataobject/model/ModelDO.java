package com.rq.satellite.module.bq.dal.dataobject.model;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 模型信息 DO
 *
 * @author 睿淇科技
 */
@TableName("om_model")
@KeySequence("om_model_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelDO extends BaseDO {

    /**
     * [id]
     */
    @TableId
    private Long id;
    /**
     * 名称
     */
    private String name;
    /**
     * 模型代码
     */
    private String code;
    /**
     * 分类类型
     */
    private String category;

    /**
     * 地图类型 zy zs
     */
    private String mapType;
    /**
     * 父类模型代码
     */
    private String parentCode;
    /**
     * 描述
     */
    private String description;
    /**
     * 独立建表
     */
    private Integer alone;
    /**
     * 模型实例表
     */
    private String modelTable;
    /**
     * 模型实例属性表
     */
    private String attributeTable;
    /**
     * 是否初始化数据
     */
    private Integer initialize;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}