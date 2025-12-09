package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import lombok.Data;

import java.util.List;

@Data
public class UavReconnaissanceParamVO  extends BaseCmdParam {
    /**
     * 待检测的六边形编号
     */
    private List<String> path;

    /**
     * 检测到的敌方棋子
     */
    private List<ProcessChessDO> enemyChessList;

}


