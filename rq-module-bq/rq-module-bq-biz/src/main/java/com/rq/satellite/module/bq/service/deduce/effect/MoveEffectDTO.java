package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

import java.util.List;

@Data
public class MoveEffectDTO {
    /**
     * 移动棋子id
     */
    private Long chessId;
    /**
     * 移动路径
     */
    private List<String> movePath;
    /**
     * 移动中轻武器射击效果
     */
    private List<MoveWeaponDTO> moveWeaponDTOList;

    /**
     * 选择的路线点
     */
    private List<String> endHexagonList;
}
