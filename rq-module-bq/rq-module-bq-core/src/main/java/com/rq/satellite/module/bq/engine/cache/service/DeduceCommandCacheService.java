package com.rq.satellite.module.bq.engine.cache.service;

import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;

import java.util.List;

public interface DeduceCommandCacheService {
    void addCommand(BaseCmdParam param);

    void updateCommand(BaseCmdParam param);

    void removeCommand(Long processId,  String taskId);

    BaseCmdParam getCommand(Long processId,  String taskId);

    List<BaseCmdParam> getCommandList(Long processId, String deductionType, String roundId);
}
