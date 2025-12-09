package com.rq.satellite.module.bq.engine.constants;


import com.rq.satellite.module.bq.engine.enums.CacheTypeEnum;


public class DeduceCacheConstant {
    public static final String PROCESS_KEY = "deduce";
    private static final String REDIS_SPLIT = ":"; // 使用常量

    public static final class DeduceKey {

        public static String getCacheKey(Long processId, CacheTypeEnum cacheTypeEnum) {
            return PROCESS_KEY + REDIS_SPLIT + processId + REDIS_SPLIT + cacheTypeEnum.getCode();
        }
    }
}
