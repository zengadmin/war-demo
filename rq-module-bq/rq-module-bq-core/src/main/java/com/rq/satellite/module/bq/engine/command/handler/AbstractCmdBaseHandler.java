package com.rq.satellite.module.bq.engine.command.handler;


import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdHandlerService;


public abstract class AbstractCmdBaseHandler<T extends BaseCmdParam> implements CmdHandlerService<T> {


    protected abstract CommonResult doHandle(T param);
}
