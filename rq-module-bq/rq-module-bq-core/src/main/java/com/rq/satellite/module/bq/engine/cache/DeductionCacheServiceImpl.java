package com.rq.satellite.module.bq.engine.cache;


import com.rq.satellite.framework.redis.util.service.RedisCacheFactory;
import com.rq.satellite.module.bq.engine.cache.service.DeduceBaseCache;
import com.rq.satellite.module.bq.engine.cache.service.DeductionCacheService;
import com.rq.satellite.module.bq.engine.constants.DeduceCacheConstant;
import com.rq.satellite.module.bq.engine.enums.CacheTypeEnum;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


/**
 * 推演缓存管理器
 * 负责管理所有推演、回合和阶段的缓存数据
 */
@Service
@Slf4j
public class DeductionCacheServiceImpl implements DeduceBaseCache, DeductionCacheService {

    /**
     * 创建新的推演
     *
     * @param processId 推演ID
     * @param type      推演类型
     * @return 新创建的推演对象
     */
    @Override
    public DeductionCacheDTO initDeduction(Long processId, Integer maxRound, LocalDateTime startTime, DeductionTypeEnum type) {
        DeductionCacheDTO deduction = new DeductionCacheDTO(processId, maxRound,startTime, type);
        RedisCacheFactory.getHashInstance().put(getDeduceKey(processId), deduction.getDeductionType(), deduction);
        return deduction;
    }
    @Override

    public void updateDeduction(Long processId, String deductionType, DeductionCacheDTO deduction) {
        DeductionCacheDTO existingDeduction = RedisCacheFactory.getHashInstance().get(getDeduceKey(processId), deduction.getDeductionType());
        if (existingDeduction != null) {
            RedisCacheFactory.getHashInstance().put(getDeduceKey(processId), deductionType, deduction);
        }
    }


    /**
     * 获取推演对象
     *
     * @param deductionType 推演类型
     * @return 推演对象，如果不存在则返回null
     */
    @Override
    public DeductionCacheDTO getDeduction(Long processId, String deductionType) {
        return RedisCacheFactory.getHashInstance().get(getDeduceKey(processId), deductionType);
    }


    @Override
    public String getDeduceKey(Long processId) {
        return DeduceCacheConstant.DeduceKey.getCacheKey(processId, CacheTypeEnum.DEDUCTION);
    }

    @Override
    public void clearDeduceData(Long processId) {
        RedisCacheFactory.getHashInstance().del(getDeduceKey(processId));
    }
}
    