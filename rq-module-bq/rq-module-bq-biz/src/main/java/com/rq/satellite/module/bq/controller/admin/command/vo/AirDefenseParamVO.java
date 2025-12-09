package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import lombok.Data;

@Data
public class AirDefenseParamVO  extends BaseCmdParam {

    /**
     * 目标六角格Id
     */
    private String targetHexagon;
}
