package com.rq.satellite.module.bq.dal.dataobject.process;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import com.sun.xml.bind.v2.TODO;
import lombok.*;

/**
 * 进程席位可控棋子 DO
 *
 * @author bq科技
 */
@TableName("bd_process_seat_chess")
@KeySequence("bd_process_seat_chess_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessSeatChessDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 类型，zs和zy
     * <p>
     * 枚举 {@link TODO bq_zs_zy 对应的类}
     */
    private String mapType;
    /**
     * 席位Id
     */
    private Long seatId;
    /**
     * 进程id
     */
    private Long processId;
    /**
     * 棋子id
     */
    private Long processChessId;
    /**
     * 树id
     */
    private String treeId;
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