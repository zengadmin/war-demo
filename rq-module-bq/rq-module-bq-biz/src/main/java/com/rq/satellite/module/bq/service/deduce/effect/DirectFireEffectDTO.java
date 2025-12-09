package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;
import org.apache.commons.math3.linear.PreconditionedIterativeLinearSolver;
@Data
public class DirectFireEffectDTO extends BaseEffect {
    /**
     * 攻击方棋子id
     */
    private Long attackerChessId;
    /**
     * 防御方棋子id
     */
    private Long defenderChessId;
    /**
     * 攻击方棋子位置
     */
    private String attackerHexagon;
    /**
     * 目标格
     */
    private String defenderHexagon;
}
