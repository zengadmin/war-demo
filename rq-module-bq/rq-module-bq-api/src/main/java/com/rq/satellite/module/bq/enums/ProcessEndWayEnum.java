package com.rq.satellite.module.bq.enums;

import lombok.Getter;

@Getter
public enum ProcessEndWayEnum {
    // 结束方式(AUTO:自动触发，HAND：手动触发，EXCEPTION：异常触发）
    AUTO("AUTO", "自动触发"),
    HAND("HAND", "手动触发"),
    EXCEPTION("EXCEPTION", "异常触发");
    private final String code;
    private final String desc;
    ProcessEndWayEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}
