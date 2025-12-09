package com.rq.satellite.module.bq.dal.dataobject.process;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 推演进程 DO
 *
 * @author 睿淇科技
 */
@TableName("bd_process")
@KeySequence("bd_process_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 想定Id
     */
    private Long scenarioId;
    /**
     * 进程名称
     */
    private String processName;
    /**
     * 推演状态(0：新建，1：等待中，2：进行中，4：暂停，8：已结束)
     */
    private Integer processState;
    /**
     * 战术地图 id
     */
    private Long zsMapId;
    /**
     * 战役地图
     */
    private Long zyMapId;
    /**
     * 步骤数
     */
    private Integer step;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 父进程id
     */
    private Long parentId;
    /**
     * 父进程时间
     */
    private LocalDate parentTime;
    /**
     * 结束方式(AUTO:自动触发，HAND：手动触发，EXCEPTION：异常触发）
     */
    private String endWay;
    /**
     * 进程类型
     */
    private Integer processType;
    /**
     * 席位类型（1：一对一；2：多对多）
     */
    private Integer seatType;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;
    /**设施损坏回合数*/
    private Integer facilityLossStartRound;
    /**设施损坏等级*/
    private Integer facilityLossLevel;
    /**设施损坏六角格Id*/
    private String facilityLossHexId;
    /**
     * zy设备点
     */
    private String zyEquipmentPoint;
}