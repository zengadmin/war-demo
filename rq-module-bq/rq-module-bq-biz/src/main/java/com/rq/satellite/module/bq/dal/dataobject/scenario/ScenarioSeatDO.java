package com.rq.satellite.module.bq.dal.dataobject.scenario;

import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 想定席位 DO
 *
 * @author admin
 */
@TableName("bd_scenario_seat")
@KeySequence("bd_scenario_seat_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScenarioSeatDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 类型
     */
    private String mapType;
    /**
     * 席位名称
     */
    private String seatName;
    /**
     * 席位角色
     */
    private Integer seatRole;
    /**
     * 想定Id
     */
    private Long scenarioId;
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
     * 席位类型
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

}