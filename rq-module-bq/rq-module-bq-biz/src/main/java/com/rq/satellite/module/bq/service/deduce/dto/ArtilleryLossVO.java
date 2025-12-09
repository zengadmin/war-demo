package com.rq.satellite.module.bq.service.deduce.dto;

import lombok.Data;

@Data
public class ArtilleryLossVO {
    private Long chessId;
    private String chessName;
    /**
     * 损失等级 裁决过程中记录
     */
    private Integer lossLevel;
}
