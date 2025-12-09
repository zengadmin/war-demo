package com.rq.satellite.module.bq.engine.command.cmd.service.impl;


import com.alibaba.fastjson.JSON;
import com.rq.satellite.framework.common.exception.enums.GlobalErrorCodeConstants;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdDispatchService;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdHandlerService;
import com.rq.satellite.module.bq.engine.command.handler.CmdHandlerFactory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class CommandDispatchServiceImpl implements CmdDispatchService {
    @Override
    public void dispatch(BaseCmdParam param) {
        CmdHandlerService cmdHandlerService = CmdHandlerFactory.getCmdHandler(param.getCmdCode());
        CommonResult result = cmdHandlerService.handle(param);
        if (!result.getCode().equals(GlobalErrorCodeConstants.SUCCESS.getCode())) {
            String message = result.getMsg();
            log.error("{}命令执行错误：message={}", param.getCmdCode(),JSON.toJSONString(message));
        }
    }
}
