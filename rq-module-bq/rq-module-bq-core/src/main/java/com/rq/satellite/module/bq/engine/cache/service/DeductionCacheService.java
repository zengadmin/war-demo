package com.rq.satellite.module.bq.engine.cache.service;

import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;

import java.time.LocalDateTime;

public interface DeductionCacheService {
    DeductionCacheDTO initDeduction(Long processId, Integer maxRound, LocalDateTime startTime, DeductionTypeEnum type);

    void updateDeduction(Long processId, String deductionType, DeductionCacheDTO deduction);

    DeductionCacheDTO getDeduction(Long processId, String deductionType);
}
