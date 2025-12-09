package com.rq.satellite.module.bq.dal.dataobject.country;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 元数据国家 DO
 *
 * @author 睿淇科技
 */
@TableName("meta_country")
@KeySequence("meta_country_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountryDO extends BaseDO {

    /**
     * id
     */
    @TableId
    private Integer id;
    /**
     * 国家/地区名称
     */
    private String name;
    /**
     * 国家代码
     */
    private String code;
    /**
     * 显示名称
     */
    private String showName;
    /**
     * 国家颜色
     */
    private String showColor;
    /**
     * 国家概述
     */
    private String summary;
    /**
     * 国旗 (1:1)
     */
    private Integer attachmentId1;
    /**
     * 国旗 (4:3)
     */
    private Integer attachmentId2;
    /**
     * 国家战斗力系数
     */
    private Integer efficiency;
    /**
     * 是否初始化数据(1:是, 不可删除; 0:不是)
     */
    private Integer initialize;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}