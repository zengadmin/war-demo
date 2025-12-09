package com.rq.satellite.module.bq.enums;

public enum CampEnum {
    RED("red","红方"),
    BLUE("blue","蓝方"),
    ADMIN("admin","导调");

    private final String code;
    private final String description;

    CampEnum(String code, String description) {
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
