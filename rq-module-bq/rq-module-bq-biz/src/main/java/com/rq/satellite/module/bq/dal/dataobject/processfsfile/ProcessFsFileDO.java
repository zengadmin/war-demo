package com.rq.satellite.module.bq.dal.dataobject.processfsfile;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 进程fs文件 DO
 *
 * @author bq科技
 */
@TableName(value = "bd_process_fs_file",autoResultMap = true)
@KeySequence("bd_process_fs_file_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessFsFileDO extends BaseDO {

    /**
     * 主键id
     */
    @TableId
    private Long id;
    /**
     * 想定id
     */
    private Long processId;
    /**
     * 想定id
     */
    private Long scenarioId;
    /**
     * 地图id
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
     * 最小值
     */
    private Double minValue;
    /**
     * 最大值
     */
    private Double maxValue;
    /**
     * fs数据
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String,Double> fsData;
}