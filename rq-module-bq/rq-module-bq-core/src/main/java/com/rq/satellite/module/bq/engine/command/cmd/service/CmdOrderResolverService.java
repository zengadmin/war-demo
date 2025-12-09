package com.rq.satellite.module.bq.engine.command.cmd.service;

import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import java.util.List;

/**
 * 命令顺序解析器：根据裁决流程计算命令优先级并排序
 */

public interface CmdOrderResolverService {


    List<BaseCmdParam> sortCommandsByDeductionFlow(List<BaseCmdParam> commandList);
}