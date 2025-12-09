package com.rq.satellite.module.bq.engine.enums;

/**
 * 阶段状态枚举
 */
public enum StageStatus {
    RED_OPERATING("红方操作中"),
    BLUE_OPERATING("蓝方操作中"),
    COMPLETED("已完成");
    
    private final String description;
    
    StageStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
    