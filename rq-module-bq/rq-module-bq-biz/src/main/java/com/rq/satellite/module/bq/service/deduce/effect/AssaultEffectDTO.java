package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

@Data
public class AssaultEffectDTO {
    private Long chessId;
    private String targetHexId;
    private String attackChessNames;
    private String defenseChessNames;
    private String result;
    private Integer facilityDamage;
}