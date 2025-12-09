package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

/**
 * 炮击效果
 */
@Data
public class ArtilleryEffectDTO extends BaseEffect {
    /**
     * 攻击者id
     */
    private Long chessId;
    /**
     * 目标id
     */
    private String targetHexagon;

    /**
     * 攻击类型
     */
    private String attackType;

    /**
     * 攻击棋子六角格id
     */
    private String chessHexId;

    /**
     * 实际命中的六角格id
     */
    private String actualHitHexId;
}
