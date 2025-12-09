package com.rq.satellite.module.bq.engine.command.cmd.service;


import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;

public interface CmdDispatchService {

    /**
     * 分发命令进行处理
     */
    void dispatch(BaseCmdParam param);
}
