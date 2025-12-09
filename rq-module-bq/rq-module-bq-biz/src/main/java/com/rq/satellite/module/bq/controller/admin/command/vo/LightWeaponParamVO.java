package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


@Data
@Schema(description = "命令下达 - 轻武器攻击参数")
public class LightWeaponParamVO extends BaseCmdParam {
    @Schema(description = "目标棋子id")
    private Long targetChessId;

    /**
     * 攻击棋子六角格id
     */
    private String chessHexId;

    /**
     * 目标六角格id
     */
    private String targetHexId;
    /**
     * 损失等级 裁决过程中记录
     */
    private Integer lossLevel;
    /**
     * 设施损失
     */
    private Integer facilityDamage;
}
