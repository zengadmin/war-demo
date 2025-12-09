package com.rq.satellite.module.bq.dal.dataobject.modelattribute;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 模型属性 DO
 *
 * @author admin
 */
@TableName("om_model_attribute")
@KeySequence("om_model_attribute_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelAttributeDO extends BaseDO {

    /**
     * [id]
     */
    @TableId
    private Long id;
    /**
     * 模型代码
     */
    private String modelCode;
    /**
     * 名称
     */
    private String name;
    /**
     * 属性代码
     */
    private String code;
    /**
     * 父属性代码
     */
    private String parentCode;
    /**
     * 前端组件类型
     */
    private String uiType;
    /**
     * 数据库类型
     */
    private String dbType;
    /**
     * 数据源类型
     */
    private String sourceType;
    /**
     * 数据源外配置-字典代码/接口地址/自定义选项
     */
    private String sourceExtend;
    /**
     * 是否数组
     */
    private Integer isArr;
    /**
     * 不可为空
     */
    private Integer notNullable;
    /**
     * 联动目标字段
     */
    private String cascadeCode;
    /**
     * 联动字段对应接口参数
     */
    private String cascadeParam;
    /**
     * 是否用于查询
     */
    private Integer isSearch;
    /**
     * 描述
     */
    private String description;
    /**
     * 属性分组id
     */
    private Integer groupId;
    /**
     * 默认值；modifiable=0时必填
     */
    private String defaultValue;
    /**
     * 是否可修改(1: 可改，0: 不可改;不可修改时,仅可查看
     */
    private Integer modifiable;
    /**
     * 步长
     */
    private Integer step;
    /**
     * 是否隐藏字段
     */
    private Integer hide;
    /**
     * 最小值
     */
    private Integer min;
    /**
     * 最大值(int/long)/最大长度(其他)
     */
    private Integer max;
    /**
     * 单位
     */
    private String unit;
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