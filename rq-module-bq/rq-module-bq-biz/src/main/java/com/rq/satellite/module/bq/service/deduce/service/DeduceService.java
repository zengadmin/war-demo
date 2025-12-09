package com.rq.satellite.module.bq.service.deduce.service;

import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;

public interface DeduceService {
    void confirmStage(DeduceProcessDTO deduceProcessDTO);

    /**
     *  GM强制结束
     */
    void gmForceEnd(Long processId);

    /**
     * 推送结束
     * @param processId 推演进程id
     */
    void pushEnd(Long processId);
    /**
     * 清理缓存
     * @param processId  推演进程id
     */
    void clearCache(Long processId);

    /**
     * 导调员强制切换回合
     */
    void gmSwitchRound(DeduceProcessDTO deduceProcessDTO);

    /**
     * 获取当前回合
     * @param processId 推演进程id
     * @param deductionType 推演类型
     * @return
     */
    RoundCacheDTO getCurrentRound(Long processId, String deductionType);
}
