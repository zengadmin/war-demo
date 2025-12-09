package com.rq.satellite.module.bq.engine.service;

import com.rq.satellite.module.bq.engine.enums.StageEnum;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.StageCacheDTO;

public interface StageRoundService {
    DeductionCacheDTO getCurrentDeduction(Long processId, String deductionType);

    RoundCacheDTO getCurrentRound(Long processId, String deductionType);

    void updateCurrentRound(Long processId, String deductionType, RoundCacheDTO round);

    StageCacheDTO getCurrentStage(Long processId, String deductionType);

    StageCacheDTO addStageToRound(RoundCacheDTO round, StageEnum stageEnum, int sequence);

    void initializeZsRoundStages(RoundCacheDTO round);

    void initializeZyRoundStages(RoundCacheDTO round);
}
