package com.rq.satellite.module.bq.enums;

/**
 * 棋子单位等级枚举
 */
public enum ChessLevelEnums {
    LEVEL0(0,"等级0"),
    LEVEL1(1,"等级1"),
    LEVEL2(2,"等级2"),
    LEVEL3(3,"等级3"),
    LEVEL4(4,"等级4"),
    LEVEL5(5,"等级5"),
    LEVEL6(6,"等级6"),
    LEVEL7(7,"等级7"),
    LEVEL8(8,"等级8"),
    LEVEL9(9,"等级9"),
    LEVEL10(10,"等级10");

    private final int code;
    private final String description;

    ChessLevelEnums(int code, String description) {
        this.code = code;
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }

    public int getCode() {
        return code;
    }
}
