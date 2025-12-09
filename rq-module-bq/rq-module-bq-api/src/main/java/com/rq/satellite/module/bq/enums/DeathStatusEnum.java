package com.rq.satellite.module.bq.enums;

import lombok.Getter;

@Getter
public enum DeathStatusEnum {
    ALIVE(0, "未死亡"),
    DEATH(1, "已死亡");
    private final Integer code;
    private final String description;
    DeathStatusEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }
}
