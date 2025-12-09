package com.rq.satellite.module.bq.engine.command.cmd.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.module.bq.engine.cache.service.DeduceCommandCacheService;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdDispatchService;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdExecuteService;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdOrderResolverService;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CmdExecuteServiceImpl implements CmdExecuteService {
    @Resource
    private DeduceCommandCacheService deduceCommandCacheService;
    @Resource
    private CmdDispatchService cmdDispatchService;
    @Override
    public void execute(Long processId, String deductionType, String roundId, String currentOperator) {
        log.info("CmdExecuteServiceImpl.execute, processId={}, deductionType={}, roundId={},currentOperator={}", processId, deductionType, roundId, currentOperator);

        // 1. 从缓存获取命令列表
        List<BaseCmdParam> commandList = deduceCommandCacheService.getCommandList(processId, deductionType, roundId);
        if (ObjectUtil.isEmpty(commandList)) {
            log.warn("未获取到命令列表，processId={}, deductionType={}, roundId={}", processId, deductionType, roundId);
            return;
        }

        // 2. 构建 cmdCode -> order 的映射（避免重复遍历枚举）
        Map<String, Integer> cmdOrderMap = Arrays.stream(CmdCodeEnums.values()).filter(cmd -> cmd.getType().equals(deductionType)).collect(Collectors.toMap(CmdCodeEnums::getCode, CmdCodeEnums::getOrder));

        // 3. 排序并执行
        commandList.stream().sorted((cmd1, cmd2) -> {
            // 获取命令顺序，未知命令排最后
            int order1 = cmdOrderMap.getOrDefault(cmd1.getCmdCode(), Integer.MAX_VALUE);
            int order2 = cmdOrderMap.getOrDefault(cmd2.getCmdCode(), Integer.MAX_VALUE);

            if (order1 != order2) {
                return Integer.compare(order1, order2);
            }

            String camp1 = cmd1.getCampCode();
            String camp2 = cmd2.getCampCode();

            // 红方放前面，蓝方放后面；若 campCode 为空或非标准值，可按原顺序或抛异常
            boolean isRed1 = currentOperator.equalsIgnoreCase(camp1);
            boolean isRed2 = currentOperator.equalsIgnoreCase(camp2);

            if (isRed1 && !isRed2) {
                return -1;
            } else if (!isRed1 && isRed2) {
                return 1;
            } else {
                return 0; // 同阵营或都非红蓝，保持相对顺序（稳定排序）
            }
        }).forEach(cmd -> {
            try {
                cmdDispatchService.dispatch(cmd);
                log.debug("命令分发成功，cmdCode={}, processId={}", cmd.getCmdCode(), cmd.getProcessId());
            } catch (Exception e) {
                log.error("命令分发失败，cmdCode={}, processId={}", cmd.getCmdCode(), cmd.getProcessId(), e);
            }
        });
        // 执行侦察
    }
}
