package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

/**
 * 轻重武器攻击效果
 */
@Data
public class AttackEffectDTO extends BaseEffect {
    /**
     * 攻击者id
     */
    private Long chessId;
    /**
     * 目标id
     */
    private Long targetChessId;
    /**
     * 攻击类型
     */
    private String attackType;

    /**
     * 攻击棋子六角格id
     */
    private String chessHexId;

    /**
     * 目标六角格id
     */
    private String targetHexId;
}
