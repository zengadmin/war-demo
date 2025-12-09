package com.rq.satellite.module.bq.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author emanjusaka
 * @Date 2025/10/11 09:57
 * @Version 1.0
 */
@Getter
@AllArgsConstructor
public enum ProcessStateEnum {
    //新建
    NEW(0, "新建"),
    //等待中
    WAITING(1, "等待中"),
    //进行中
    RUNNING(2, "进行中"),
    //暂停中
    PAUSING(4, "暂停中"),
    // 已结束
    ENDING(8, "已结束"),
    ;

    private final int code;
    private final String description;

    public boolean isMatch(Integer code) {
        return this.code == code;
    }
}
