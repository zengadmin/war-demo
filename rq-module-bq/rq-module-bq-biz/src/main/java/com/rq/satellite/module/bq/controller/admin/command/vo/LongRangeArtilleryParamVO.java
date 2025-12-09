package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.service.deduce.dto.LongRangeArtilleryDTO;
import lombok.Data;

import java.util.List;

@Data
public class LongRangeArtilleryParamVO extends BaseCmdParam {
    /**
     * 目标六角格Id
     */
    private String targetHexagon;
    /**
     * 远程炮兵打击目标的死亡棋子
     */
    List<ProcessChessDO> processChessDieList;
    /**
     * 远程炮兵打击目标
     */
    List<LongRangeArtilleryDTO> longRangeArtilleryDTOList;
}
