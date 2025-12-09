package com.rq.satellite.module.bq.enums;

/**
 * 棋子大类枚举
 */
public enum ChessModelCodeEnums {
    ZS_UNIT("chess_template_zs_unit","ZS普通单位"),
    ZS_ARTILLERY("chess_template_zs_artillery","ZS炮兵"),
    ZS_FORCE("chess_template_zs_force","ZS专业力量"),
    ZS_FACILITY("chess_template_zs_facility","ZS专业设施"),
    ZY_UNIT("chess_template_zy_unit","ZY单位"),
    ZY_FORCE("chess_template_zy_force","ZY专业力量");

    private final String code;
    private final String description;

    ChessModelCodeEnums(String code, String description) {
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
