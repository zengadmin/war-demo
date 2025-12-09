package com.rq.satellite.module.bq.dal.dataobject.scenario;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

import java.util.Map;

/**
 * 想定fs文件 DO
 *
 * @author bq科技
 */
@TableName(value = "bd_scenario_fs_file",autoResultMap = true)
@KeySequence("bd_scenario_fs_file_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioFsFileDO extends BaseDO {

    /**
     * 主键id
     */
    @TableId
    private Long id;
    /**
     * 想定id
     */
    private Long scenarioId;
    /**
     * 地图类型
     */
    private String mapType;
    /**
     * 压缩包文件名称
     */
    private String fileName;
    /**
     * 小时数
     */
    private Double hour;
    /**
     * fs数据
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String,Double> fsData;

    /**
     * fs数据最小值
     */
    private Double minValue;

    /**
     * fs数据最大值
     */
    private Double maxValue;

}