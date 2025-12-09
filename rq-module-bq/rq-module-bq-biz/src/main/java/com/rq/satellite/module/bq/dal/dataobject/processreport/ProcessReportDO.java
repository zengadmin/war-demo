package com.rq.satellite.module.bq.dal.dataobject.processreport;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 推演进程战报记录 DO
 *
 * @author bq科技
 */
@TableName("bd_process_report")
@KeySequence("bd_process_report_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessReportDO extends BaseDO {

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
     *  zy zs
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
     * 棋子id
     */
    private Long chessId;
    /**
     * 棋子名称
     */
    private String chessName;
    /**
     * 棋子图片
     */
    private String attachmentUrl;
    /**
     * 命令编号
     */
    private String cmdCode;
    /**
     * 扩展字段
     */
    private String data;
    /**
     * 战报结果
     */
    private String reportResult;

}