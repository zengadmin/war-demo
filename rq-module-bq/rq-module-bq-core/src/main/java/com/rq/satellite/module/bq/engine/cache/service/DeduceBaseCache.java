package com.rq.satellite.module.bq.engine.cache.service;


public interface DeduceBaseCache {

    String getDeduceKey(Long processId);

    void clearDeduceData(Long processId);

}
