package com.rq.satellite.module.bq.service.deduce.cache;

import com.rq.satellite.framework.redis.util.service.RedisCacheFactory;
import com.rq.satellite.module.bq.engine.cache.service.DeduceBaseCache;
import com.rq.satellite.module.bq.engine.constants.DeduceCacheConstant;
import com.rq.satellite.module.bq.engine.enums.CacheTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class DeduceSearchCacheServiceImpl implements DeduceBaseCache, DeduceSearchCacheService {
    @Override
    public void addSearchChess(Long processId, String deductionType, String campCode, List<Long> idList) {
        if (processId != null && deductionType != null && campCode != null && idList != null) {
            RedisCacheFactory.getHashInstance().put(getDeduceKey(processId), deductionType + "_" + campCode, (Serializable) idList);
        }
    }

    @Override
    public void addUavSearchFsData(Long processId, String deductionType, String campCode, Map<String, Double> fsData) {
        if (processId != null && deductionType != null && campCode != null && fsData != null) {
            RedisCacheFactory.getHashInstance().put(getUavDeduceKey(processId), deductionType + "_" + campCode, (Serializable) fsData);
        }
    }

    @Override
    public void delSearchChess(Long processId, String deductionType, String campCode) {
        if (processId != null && deductionType != null && campCode != null) {
            RedisCacheFactory.getHashInstance().delete(getDeduceKey(processId), deductionType + "_" + campCode);
        }
    }

    @Override
    public void delUavSearchFsData(Long processId, String deductionType, String campCode) {
        if (processId != null && deductionType != null && campCode != null) {
            RedisCacheFactory.getHashInstance().delete(getUavDeduceKey(processId), deductionType + "_" + campCode);
        }
    }

    @Override
    public List<Long> getSearchChess(Long processId, String deductionType, String campCode) {
        return RedisCacheFactory.getHashInstance().get(getDeduceKey(processId), deductionType + "_" + campCode);
    }

    @Override
    public Map<String, Double> getUavSearchFsData(Long processId, String deductionType, String campCode) {
        return RedisCacheFactory.getHashInstance().get(getUavDeduceKey(processId), deductionType + "_" + campCode);
    }


    @Override
    public String getDeduceKey(Long processId) {
        return DeduceCacheConstant.DeduceKey.getCacheKey(processId, CacheTypeEnum.DEDUCE_SEARCH_CACHE);
    }
    public String getUavDeduceKey(Long processId) {
        return DeduceCacheConstant.DeduceKey.getCacheKey(processId, CacheTypeEnum.DEDUCE_UAV_CACHE);
    }


    @Override
    public void clearDeduceData(Long processId) {
        RedisCacheFactory.getHashInstance().del(getDeduceKey(processId));
        RedisCacheFactory.getHashInstance().del(getUavDeduceKey(processId));
    }

    @Override
    public void clearUavSearchFsData(Long processId) {
        RedisCacheFactory.getHashInstance().del(getUavDeduceKey(processId));
    }
}
