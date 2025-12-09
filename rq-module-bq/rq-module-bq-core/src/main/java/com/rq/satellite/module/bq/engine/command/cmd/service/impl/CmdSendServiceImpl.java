package com.rq.satellite.module.bq.engine.command.cmd.service.impl;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdHandlerService;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdSendService;
import com.rq.satellite.module.bq.engine.command.handler.CmdHandlerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;


@Slf4j
@Service
public class CmdSendServiceImpl implements CmdSendService {

    private CmdHandlerService getHandler(String cmdCode) {
        assert cmdCode != null;
        CmdHandlerService handler = CmdHandlerFactory.getCmdHandler(cmdCode);
        if (handler == null) {
            log.warn("未匹配到命令执行handler, cmdCode = {}", cmdCode);
        }
        return handler;
    }

    @Override
    public <T extends BaseCmdParam> CommonResult sendCmd(T param) {
        CmdHandlerService handler = getHandler(param.getCmdCode());
        if (handler == null) {
            return CommonResult.error(ENGINE_HANDLER_NOt_FOUND);
        }
        try {
            return handler.send(param);
        } catch (Exception e) {
            log.error("命令下达失败, cmdCode = {}, error = {}", param.getCmdCode(), e.getMessage(), e);
            return CommonResult.error(ENGINE_COMMAND_SEND_ERROR);
        }
    }
}








