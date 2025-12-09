package com.rq.satellite.module.bq.service.deduce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LongRangeArtilleryDTO {
    /**
     * 棋子id
     */
    private Long chessId;
    /**
     *  棋子名称
     */
    private String chessName;
    /**
     *  损失等级
     */
    private Float lossLevel;
}
