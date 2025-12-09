package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import lombok.Data;

/**
 * 间瞄攻击参数
 */
@Data
public class IndirectFireParamVO extends BaseCmdParam {
    /**
     * 目标棋子Id
     */
    private Long defenderChessId;
    /**
     * 攻击方损失等级
     */
    Float attackerLossLevel ;
    /**
     * 防守方损失等级
     */
    Float defenderLossLevel ;
    /**
     * 攻击方六边形Id
     */
    private String attackerHexId;
    /**
     * 防守方六边形Id
     */
    private String defenderHexId;
}
