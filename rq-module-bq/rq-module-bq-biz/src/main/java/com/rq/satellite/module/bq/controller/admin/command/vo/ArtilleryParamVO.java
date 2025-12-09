package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.service.deduce.dto.ArtilleryLossVO;
import lombok.Data;

import java.util.List;

/**
 * 炮击参数
 */
@Data
public class ArtilleryParamVO extends BaseCmdParam {
    /**
     * 目标六角格Id
     */
    private String targetHexagon;
    /**
     * 炮击目标的死亡棋子
     */
    List<ProcessChessDO> processChessDieList;

    /**
     * 攻击棋子六角格id
     */
    private String chessHexId;

    /**
     * 目标六角格id
     */
    private String targetHexId;

    /**
     * 炮击目标的损失棋子
     */
   private List<ArtilleryLossVO> artilleryLossList;
   /**
     * 实际命中的六角格id
     */
   private String actualHitHexId;

    /**
     * 设施损失
     */
   private Integer facilityDamage;
}
