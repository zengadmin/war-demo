package com.rq.satellite.module.bq.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author emanjusaka
 * @Date 2025/10/11 10:25
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum DeduceEndWayEnum {
    AUTO("AUTO", "自动触发"),
    HAND("HAND", "手动触发"),
    EXCEPTION("EXCEPTION", "异常触发");

    private final String code;
    private final String description;
}
