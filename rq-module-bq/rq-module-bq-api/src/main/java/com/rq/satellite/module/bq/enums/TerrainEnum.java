package com.rq.satellite.module.bq.enums;

/**
 * ZS、ZY地形枚举
 */
public enum TerrainEnum {
    ZS_PD("平地","平地"),
    ZS_CD("草地","草地"),
    ZS_DL("道路","道路"),
    ZS_JZBY("建筑边缘","建筑边缘"),
    ZS_PTSN("普通室内","普通室内"),
    ZS_JGSN("坚固室内","坚固室内"),
    ZS_FWRK("房屋入口","房屋入口"),
    ZS_PTSN_SCSS("室内（生产设施）","室内（生产设施）"),
    ZS_JZBY_SCSS("建筑边缘（生产设施）","建筑边缘（生产设施）"),
    ZS_PTSN_CCSS("室内（存储设施）","室内（存储设施）"),
    ZS_JZBY_CCSS("建筑边缘（存储设施）","建筑边缘（存储设施）"),
    ZS_SY("水域","水域"),
    ZS_WQ("围墙","围墙"),
    ZY_PD("平地","平地"),
    ZY_SD("山地","山地"),
    ZY_GL("公路","公路"),
    ZY_XL("小路","小路"),
    ZY_JMD("居民地","居民地"),
    ZY_QQD("崎岖地","崎岖地"),
    ZY_DY("陡崖","陡崖"),
    ZY_SY("水域","水域");

    private final String code;
    private final String description;

    TerrainEnum(String code, String description) {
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
