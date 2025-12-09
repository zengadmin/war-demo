package com.rq.satellite.module.bq.engine.cache;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.rq.satellite.module.bq.engine.cache.service.DeduceBaseCache;
import com.rq.satellite.module.bq.engine.cache.service.DeduceCommandCacheService;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.constants.DeduceCacheConstant;
import com.rq.satellite.module.bq.engine.enums.CacheTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.rq.satellite.framework.redis.util.service.RedisCacheFactory;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;


@Slf4j
@Service
public class DeduceCommandCacheServiceImpl implements DeduceBaseCache, DeduceCommandCacheService {
    @Override
    public void addCommand(BaseCmdParam param) {
        if (ObjectUtil.isEmpty(param.getTaskId())) {
            log.error("添加命令参数异常,param={}", JSON.toJSONString(param));
            return;
        }
        RedisCacheFactory.getHashInstance().put(getDeduceKey(param.getProcessId()), param.getTaskId().toString(), (Serializable) param);
    }
@Override
    public void updateCommand(BaseCmdParam param) {
        removeCommand(param.getProcessId(), param.getTaskId());
        addCommand(param);
    }

    @Override
    public void removeCommand(Long processId, String taskId) {
        BaseCmdParam cmd = getCommand(processId, taskId);
        if (ObjectUtil.isEmpty(cmd)) {
            return;
        }
        RedisCacheFactory.getHashInstance().delete(getDeduceKey(processId), taskId);
    }
    @Override
    public BaseCmdParam getCommand(Long processId, String taskId) {
        return RedisCacheFactory.getHashInstance().get(getDeduceKey(processId), taskId);
    }

    /**
     * 获取当前推演，当前回合的命令
     *
     * @param processId
     * @param roundId
     * @return
     */
    @Override
    public List<BaseCmdParam> getCommandList(Long processId, String deductionType, String roundId) {
        List<BaseCmdParam> cmdParamList = this.getCommandList(processId);
        return cmdParamList.stream().filter(cmdParam -> cmdParam.getDeductionType().equals(deductionType) && cmdParam.getRoundId().equals(roundId)).collect(Collectors.toList());
    }

    public List<BaseCmdParam> getCommandList(Long processId) {
        return RedisCacheFactory.getHashInstance().hValues(getDeduceKey(processId));
    }

    @Override
    public String getDeduceKey(Long processId) {
        return DeduceCacheConstant.DeduceKey.getCacheKey(processId, CacheTypeEnum.PROCESS_COMMAND_CACHE);
    }


    @Override
    public void clearDeduceData(Long processId) {
        RedisCacheFactory.getHashInstance().del(getDeduceKey(processId));
    }
}
