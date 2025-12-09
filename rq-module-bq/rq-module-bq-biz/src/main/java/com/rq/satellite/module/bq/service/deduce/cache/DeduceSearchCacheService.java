package com.rq.satellite.module.bq.service.deduce.cache;

import java.util.List;
import java.util.Map;

public interface DeduceSearchCacheService {

    void addSearchChess(Long processId, String deductionType, String campCode, List<Long> idList);

    void delSearchChess(Long processId, String deductionType, String campCode);

    List<Long> getSearchChess(Long processId, String deductionType, String campCode);


    /**
     * 添加无人机侦察结果
     */
    void addUavSearchFsData(Long processId, String deductionType, String campCode, Map<String, Double> fsData);

    void delUavSearchFsData(Long processId, String deductionType, String campCode);


    Map<String, Double> getUavSearchFsData(Long processId, String deductionType, String campCode);

    void clearUavSearchFsData(Long processId);
}
