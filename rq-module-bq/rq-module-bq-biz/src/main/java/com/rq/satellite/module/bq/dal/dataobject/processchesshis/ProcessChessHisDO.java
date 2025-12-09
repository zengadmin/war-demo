package com.rq.satellite.module.bq.dal.dataobject.processchesshis;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;

/**
 * 推演进程棋子表历史记录 DO
 *
 * @author bq科技
 */
@TableName(value="bd_process_chess_his", autoResultMap = true)
@KeySequence("bd_process_chess_his_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessChessHisDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;

    private Long processChessId;
    /**
     * 进程Id
     */
    private Long processId;
    /**
     * 进程席位 id
     */
    private Long processSeatId;
    /**
     * 作战级别，zs和zy
     */
    private String mapType;
    /**
     * 推演方 blue red
     */
    private String campCode;
    /**
     * 回合数
     */
    private Integer roundId;
    /**
     * 棋子类型
     */
    private String chessType;

    @TableField(value = "data", typeHandler = JacksonTypeHandler.class)
    private ChessEntityVO data;
    /**
     * 棋子名称
     */
    private String chessName;
    /**
     * 经度
     */
    private String lon;
    /**
     * 纬度
     */
    private String lat;
    /**
     * 级别
     */
    private Integer lv;
    /**
     * 高
     */
    private String z;
    /**
     * 是否部署
     */
    private Integer isDeploy;
    /**
     * 状态:隐蔽 埋伏 机动 默认 未行动
     */
    private String status;
    /**
     * 压制状态 0未压制  1压制 默认0
     */
    private Integer specialStatus;
    /**
     * 死亡状态 0 未死亡 1死亡 默认0
     */
    private Integer deathStatus;
    /**
     * 六角格id
     */
    private String hexId;
    /**
     * 六角格数据 json
     */
    @TableField(value = "hex_data", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> hexData;
    /**
     * 图片地址
     */
    private String picUrl;
    /**
     * 远程炮兵打击回合编号
     */
    private Integer rangeRoundNumber;
    /**
     * 轰炸回合编号
     */
    private Integer bombingRoundNumber;

}