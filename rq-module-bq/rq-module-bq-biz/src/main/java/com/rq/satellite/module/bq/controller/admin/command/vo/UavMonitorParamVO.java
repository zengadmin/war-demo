package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class UavMonitorParamVO extends BaseCmdParam {
    /**
     * 待检测的六边形编号
     */
    private List<String> path;

    /**
     * 检测到的fs 数据
     */
    private Map<String, Double> monitorData;

}
