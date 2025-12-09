package com.rq.satellite.module.bq.service.deduce.effect;

import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import lombok.Data;

@Data
public class StageRoundDTO {
    /**
     * zs推演缓存
     */
    private DeductionCacheDTO zsDeduction;
    /**
     * zy推演缓存
     */
    private DeductionCacheDTO zyDeduction;
}
