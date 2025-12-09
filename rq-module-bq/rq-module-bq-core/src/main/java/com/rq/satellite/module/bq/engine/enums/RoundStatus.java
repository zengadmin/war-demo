package com.rq.satellite.module.bq.engine.enums;

/**
 * 回合状态枚举
 */
public enum RoundStatus {
    PREPARING("准备中"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成");
    
    private final String description;
    
    RoundStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
    