package com.rq.satellite.module.bq.engine.enums;

/**
 * 阶段类型枚举
 * 区分战术推演和战役推演的不同阶段
 */
public enum StageEnum {
    // 战术推演阶段
    ZS_COMMAND("zs_command","命令阶段"),
    ZS_DISPLAY("zs_display","裁决显示阶段"),

    // 战役推演阶段
    ZY_COMMAND("zy_command","命令阶段"),
    ZY_DISPLAY("zy_display","裁决显示阶段"),
    ;

    private final String code;
    private final String description;

    StageEnum(String code, String description) {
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
    