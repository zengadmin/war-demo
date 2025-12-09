package com.rq.satellite.module.bq.enums;

/**
 * 装甲类型枚举
 */
public enum ArmorTypeEnums {
    COMPOSITE("复合装甲", "复合装甲", 0),
    HEAVY("重型装甲", "重型装甲", 1),
    MEDIUM("中型装甲", "中型装甲", 2),
    LIGHT("轻型装甲", "轻型装甲", 3);

    private final String code;
    private final String description;
    private final int colIndex;

    ArmorTypeEnums(String code, String description, int colIndex) {
        this.code = code;
        this.description = description;
        this.colIndex = colIndex;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public int getColIndex() {
        return colIndex;
    }

    /**
     * 根据描述（如"轻型装甲"）获取对应的枚举项
     */
    public static ArmorTypeEnums fromDescription(String description) {
        for (ArmorTypeEnums type : values()) {
            if (type.description.equals(description)) {
                return type;
            }
        }
        throw new IllegalArgumentException("未知的装甲类型: " + description);
    }
}