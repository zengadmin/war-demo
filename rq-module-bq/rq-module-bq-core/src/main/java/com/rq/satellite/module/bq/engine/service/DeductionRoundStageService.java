package com.rq.satellite.module.bq.engine.service;

import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;

/**
 * 推演服务接口
 * 定义推演系统的核心业务逻辑
 */
public interface DeductionRoundStageService {

    /**
     * 创建推演
     *
     */
    void createDeduction(DeduceProcessDTO deduceProcessDTO);

    /**
     * 开始推演
     *
     */
    void startDeduction(DeduceProcessDTO deduceProcessDTO);

    /**
     * 确认阶段完成
     *
     */
    DeductionCacheDTO confirmStageCompletion(DeduceProcessDTO deduceProcessDTO);

    Boolean executeZsStage(DeductionCacheDTO deduction);

    /**
     * 导调员强制切换阶段
     */
    void gmSwitchStage(DeduceProcessDTO deduceProcessDTO);

    /**
     * 导调员强制切换回合
     */
    void gmSwitchRound(DeduceProcessDTO deduceProcessDTO);


    void completeRoundAndProceed(DeductionCacheDTO deduction, RoundCacheDTO round);

    void startNextRound(DeductionCacheDTO deduction);

    void startFirstStage(RoundCacheDTO round);
}
    