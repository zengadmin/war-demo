package com.rq.satellite.module.bq.engine.command.cmd.service;


import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;



 public interface CmdHandlerService<T extends BaseCmdParam> {

    /**
     * 命令下达
     * @param param
     * @return
     */
    CommonResult send(T param);

    /**
     * @param param : 命令参数
     * @return : void
     * @Description: 命令处理分发
     */
    CommonResult handle(T param);
}
