package com.rq.satellite.module.bq.engine.command.cmd.service;

public interface CmdExecuteService {
    void execute(Long processId,String deductionType,String roundId,String currentOperator);
}
