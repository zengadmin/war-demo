package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

@Data
public class MoveWeaponDTO {
    /**
     * 移动前位置
     */
    private String currentHexagon;
    /**
     * 目标位置
     */
    private String targetHexagon;
    /**
     * 目标棋子id
     */
    private Long targetChessId;
}
