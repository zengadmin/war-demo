package com.rq.satellite.module.bq.engine.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum CacheTypeEnum {
    DEDUCTION("deduction", "推演对象ZS和ZY"),
    PROCESS_COMMAND_CACHE("processCommand", "推演命令"),
    DEDUCE_SEARCH_CACHE("deduce_search_cache", "推演侦察的棋子"),
    DEDUCE_UAV_CACHE("deduce_uav_cache", "无人机监测"),
    ;
    private final String code;
    private final String desc;

}
