package com.rq.satellite.module.bq.enums;

/**
 * 推演类型枚举
 * ZY: 战役推演
 * ZS: 战术推演
 */
public enum DeductionTypeEnum {
    ZY("zy","战役推演"),
    ZS("zs","战术推演");

    private final String code;
    private final String description;

    DeductionTypeEnum(String code,String description) {
        this.code = code;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return code;
    }
}
    