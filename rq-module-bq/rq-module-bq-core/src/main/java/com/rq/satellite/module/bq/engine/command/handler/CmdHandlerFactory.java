package com.rq.satellite.module.bq.engine.command.handler;


import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdHandlerService;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


@Component
public class CmdHandlerFactory implements ApplicationContextAware {
    public static final Map<String, CmdHandlerService> CMD_HANDLER_SERVICE_MAP = new HashMap<>();

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        applicationContext.getBeansWithAnnotation(CmdHandlerType.class).entrySet().iterator().forEachRemaining(entrySet -> {
            CMD_HANDLER_SERVICE_MAP.put(entrySet.getValue().getClass().getAnnotation(CmdHandlerType.class).value().getCode(), (CmdHandlerService) entrySet.getValue());
        });
    }

    public static CmdHandlerService getCmdHandler(String code) {
        return CMD_HANDLER_SERVICE_MAP.get(code);
    }
}
