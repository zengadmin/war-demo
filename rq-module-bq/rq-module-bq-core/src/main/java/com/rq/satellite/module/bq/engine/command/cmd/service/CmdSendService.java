package com.rq.satellite.module.bq.engine.command.cmd.service;


import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;

/**
 * @ description: 命令添加
 */
public interface CmdSendService {

    /**
     * @param param: 命令参数
     * @ description: 发送命令
     */
    <T extends BaseCmdParam> CommonResult sendCmd(T param);
}
