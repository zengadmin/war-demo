package com.rq.satellite.module.bq.enums;

/**
 * 棋子单位状态枚举
 */
public enum ChessStatusEnums {
    HIDE("隐蔽","隐蔽"),
    MOVE("机动","机动"),
    ATTACK("攻击","攻击"),
    NO_ACTION("未行动","未行动"),
    AMBUSH("埋伏","埋伏");

    private final String code;
    private final String description;

    ChessStatusEnums(String code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }

    public String getCode() {
        return code;
    }

    public boolean isMatch(String code) {
        return this.code.equals(code);
    }
}
