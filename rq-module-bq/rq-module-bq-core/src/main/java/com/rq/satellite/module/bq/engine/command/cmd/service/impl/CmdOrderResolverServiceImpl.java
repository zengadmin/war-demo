package com.rq.satellite.module.bq.engine.command.cmd.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdOrderResolverService;
import com.rq.satellite.module.bq.engine.enums.DeductionFlowEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
/**
 * 命令顺序解析器：根据裁决流程计算命令优先级并排序
 */
@Service
@Slf4j
public class CmdOrderResolverServiceImpl implements CmdOrderResolverService {
    /**
     * 对命令列表按裁决流程顺序排序
     * @param commandList 待排序的命令列表
     * @return 按优先级排序后的命令列表
     */
    @Override
    public List<BaseCmdParam> sortCommandsByDeductionFlow(List<BaseCmdParam> commandList) {
        if (CollectionUtils.isEmpty(commandList)) {
            log.info("待排序的命令列表为空");
            return Collections.emptyList();
        }

        // 按“裁决类型→执行优先级”排序
        return commandList.stream()
                .sorted(Comparator.comparingInt(this::getCommandPriority))
                .collect(Collectors.toList());
    }

    /**
     * 计算单个命令的执行优先级
     * @param cmdParam 命令参数
     * @return 优先级（值越小，执行越靠前）
     */
    private Integer getCommandPriority(BaseCmdParam cmdParam) {
        String deductionType = cmdParam.getDeductionType();
        String cmdCode = cmdParam.getCmdCode();

        // 校验必要参数
        if (ObjectUtil.isEmpty(deductionType) || ObjectUtil.isEmpty(cmdCode)) {
            log.error("命令参数不完整，无法计算优先级，processId={}, cmdCode={}, deductionType={}",
                    cmdParam.getProcessId(), cmdCode, deductionType);
            return 100; // 不完整命令默认低优先级
        }

        // 从枚举中获取优先级
        return DeductionFlowEnum.getPriorityByTypeAndCmdCode(deductionType, cmdCode);
    }
}
