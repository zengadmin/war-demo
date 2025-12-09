package com.rq.satellite.module.bq.enums;

/**
 * 棋子小类枚举
 */
public enum ChessSmallTypeEnums {
    BB("步兵", "步兵"),
    MB("摩步", "摩步"),
    JB("机步", "机步"),
    ZJ("装甲", "装甲"),
    PB("炮兵", "炮兵"),
    FKB("防空兵", "防空兵"),
    ZY("专业监测", "专业监测"),
    SCSS("生产设施", "生产设施"),
    CCSS("存储设施", "存储设施"),
    ZSJ("直升机", "直升机"),
    HZJ("轰炸机", "轰炸机"),
    WRJ("无人机", "无人机"),
    ;

    private final String code;
    private final String description;

    ChessSmallTypeEnums(String code, String description) {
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

    /**
     * 判断是否是人员
     * @param type
     * @return
     */
    public static Boolean isPersonal(String type) {
        return type.equals(ChessSmallTypeEnums.BB.getCode())
                ||type.equals(ChessSmallTypeEnums.MB.getCode())
                ||type.equals(ChessSmallTypeEnums.JB.getCode())
                ||type.equals(ChessSmallTypeEnums.ZY.getCode());
    }
    /**
     * 判断是否是车辆
     * @param type
     * @return
     */
    public static Boolean isCar(String type) {
        return type.equals(ChessSmallTypeEnums.ZJ.getCode())
                || type.equals(ChessSmallTypeEnums.PB.getCode())
                || type.equals(ChessSmallTypeEnums.FKB.getCode());
    }
    /**
     * 判断是否是设施
     * @param type
     * @return
     */
    public static Boolean isFacility(String type) {
        return type.equals(ChessSmallTypeEnums.SCSS.getCode())
                || type.equals(ChessSmallTypeEnums.CCSS.getCode());
    }

    /**
     *  是否是无人机
     * @param type
     * @return
     */
    public static Boolean isUAV(String type) {
        return WRJ.getCode().equals(type);
    }


    /**
     *  是否是直升机
     * @param type
     * @return
     */
    public static Boolean isHelicopter(String type) {
        return ZSJ.getCode().equals(type);
    }

    /**
     * 是否是步兵、摩步、机步 的无人机侦察
     */
    public static boolean isUavSearch(String type) {
        return BB.isMatch( type) || MB.isMatch(type) || JB.isMatch(type);
    }
}
