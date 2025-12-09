package com.rq.satellite.module.bq.dal.dataobject.process;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 推演进程席位 DO
 *
 * @author bq科技
 */
@TableName("bd_process_seat")
@KeySequence("bd_process_seat_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessSeatDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 想定席位 id
     */
    private Long scenarioSeatId;
    /**
     * 席位名称
     */
    private String seatName;
    /**
     * 推演进程Id
     */
    private Long processId;
    /**
     * 推演类型
     */
    private String mapType;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 用户名称
     */
    private String userName;
    /**
     * 国家Id
     */
    private Integer countryId;
    /**
     * 所属阵营
     */
    private String campCode;
    /**
     * 席位密码
     */
    private String seatPassword;
    /**
     * 是否完成任务规划 0：未完成、1：已完成
     */
    private Integer isPlan;
    /**
     * 席位角色
     */
    private String seatRole;
    /**
     * 席位权限
     */
    private String seatPower;
    /**
     * 席位状态
     */
    private String seatState;
    /**
     * 操作人Id
     */
    private Integer opId;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}