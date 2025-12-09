package com.rq.satellite.module.bq.dal.dataobject.processtask;

import lombok.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 推演进程命令任务 DO
 *
 * @author bq科技
 */
@TableName("bd_process_task")
@KeySequence("bd_process_task_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessTaskDO extends BaseDO {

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
     * 命令code
     */
    private String cmdCode;
    /**
     * 攻击方棋子Id
     */
    private Long processChessId;
    /**
     * 阵营类型红方red;蓝方blue;导演方admin
     */
    private String campCode;
    /**
     * 棋子名称
     */
    private String chessName;
    /**
     * 执行状态 1未执行，2已执行
     */
    private Integer cmdState;
    /**
     * 命令扩展数据
     */
    private String data;
    /**
     * 目标棋子id
     */
    private Long targetChessId;
    /**
     * 目标位置hexId
     */
    private String targetHexId;
    /**
     * 命令作战开始时间
     */
    private LocalDateTime startFightTime;
    /**
     * 命令作战结束时间
     */
    private LocalDateTime endFightTime;
    /**
     * 命令持续时间单位秒
     */
    private Long continueTime;
    /**
     * 裁决命令作战结束时间
     */
    private LocalDateTime adjEndFightTime;
    /**
     * 行动手段的策略
     */
    private String processStrategy;
    /**
     * 策略值
     */
    private String estimateData;
    /**
     * 命令类型
     */
    private String taskType;

}