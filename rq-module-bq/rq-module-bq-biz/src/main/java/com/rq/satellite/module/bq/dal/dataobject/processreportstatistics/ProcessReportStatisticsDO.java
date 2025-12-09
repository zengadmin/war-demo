package com.rq.satellite.module.bq.dal.dataobject.processreportstatistics;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 推演进程统计 DO
 *
 * @author bq科技
 */
@TableName("bd_process_report_statistics")
@KeySequence("bd_process_report_statistics_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessReportStatisticsDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 进程Id
     */
    private Long processId;
    /**
     * 作战级别zy zs
     */
    private String mapType;
    /**
     * 阵营类型 blue red
     */
    private String campCode;
    /**
     * 回合id
     */
    private String roundId;
    /**
     * 命令编号
     */
    private String cmdCode;
    /**
     * 推演棋子id
     */
    private Long processChessId;
    /**
     * 目标推演棋子id
     */
    private Long targetProcessChessId;
    /**
     * 被攻击棋子损失等级
     */
    private Integer lossLevel;
    /**
     * 被攻击棋子是否死亡 ：0未 1死
     */
    private Integer deathStatus;
    /**
     * 扩展字段
     */
    private String data;

}