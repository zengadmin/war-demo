package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.service.deduce.dto.BombingDTO;
import lombok.Data;

import java.util.List;
@Data
public class BombingParamVO extends BaseCmdParam {
    /**
     * 目标六角格Id
     */
    private String targetHexagon;
    /**
     * 轰炸打击目标的死亡棋子
     */
    List<ProcessChessDO> processChessDieList;
    /**
     * 轰炸打击的受损棋子
     */
    List<BombingDTO> bombingDTOList;
    /**
     * 轰炸打击目标六角格内棋子
     */
    List<ProcessChessDO> targetChess;

}
