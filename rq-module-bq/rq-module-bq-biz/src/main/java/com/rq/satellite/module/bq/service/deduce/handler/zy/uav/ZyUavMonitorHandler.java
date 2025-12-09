package com.rq.satellite.module.bq.service.deduce.handler.zy.uav;

import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.service.deduce.handler.zs.uav.ZsUavMonitorHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZY_CMD_UAV_MONITOR)
public class ZyUavMonitorHandler extends ZsUavMonitorHandler {

}
