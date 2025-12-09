package com.rq.satellite.module.bq.enums;

import lombok.Getter;

@Getter
public enum EnableStatusEnum {
    ENABLE(1,"启用"),
    DISABLE(0,"禁用");
    private final Integer value;
    private final String label;

    EnableStatusEnum(Integer value, String label) {
        this.value = value;
        this.label = label;
    }

    public boolean match(Integer value) {
        return this.value.equals(value);
    }
}
