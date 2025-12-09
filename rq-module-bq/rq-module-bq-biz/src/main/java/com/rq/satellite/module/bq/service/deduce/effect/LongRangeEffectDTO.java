package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

@Data
public class LongRangeEffectDTO  extends BaseEffect{
    /**
     * 攻击方棋子id
     */
    private Long attackerChessId;
    /**
     * 攻击方棋子位置
     */
    private String attackerHexagon;
    /**
     * 目标格
     */
    private String defenderHexagon;
}
