package com.rq.satellite.module.bq.enums;

public enum CmdCodeEnums {
    ZS_CMD_LIGHT_WEAPON_FIRE("zs_light_weapon_fire", "轻武器射击",1,"zs"),
    ZS_CMD_HEAVY_WEAPON_FIRE("zs_heavy_weapon_fire", "重武器射击",2,"zs"),
    ZS_CMD_ARTILLERY("zs_artillery", "炮击",3,"zs"),
    ZS_CMD_ASSAULT("zs_assault", "突击",4,"zs"),
    ZS_CMD_UAV_MONITOR("zs_uav_monitor", "无人机监测",5,"zs"),
    ZS_CMD_MOVE("zs_move", "机动",6,"zs"),
    ZS_CMD_STATE_TRANSITION("zs_state_transition", "状态转化",7,"zs"),

    ZY_CMD_UAV_MONITOR("zy_uav_monitor", "无人机监测",0,"zs"),
    ZY_CMD_DIRECT_FIRE("zy_direct_fire", "直瞄射击", 1, "zy"),
    ZY_CMD_INDIRECT_FIRE("zy_indirect_fire", "间瞄攻击", 2, "zy"),
    ZY_CMD_LONG_RANGE_ARTILLERY("zy_long_range_artillery", "远程炮兵打击", 3, "zy"),
    ZY_CMD_BOMBING("zy_bombing", "轰炸", 4, "zy"),
    ZY_CMD_AIR_DEFENSE("zy_air_defense", "防空", 5, "zy"),
    ZY_CMD_UAV_RECONNAISSANCE("zy_uav_reconnaissance", "无人机侦察", 6, "zy"),
    ZY_CMD_MOVE("zy_move", "机动", 7, "zy"),
    UNKNOWN("unknown", "未知命令" ,100,"other");
    /**
     * 命令码
     */
    private String code;
    /**
     * 描述
     */
    private String description;
    /**
     * 顺序
     */
    private Integer order;
    /**
     * 类型
     */
    private String type;
    CmdCodeEnums(String code, String description,Integer order,String type) {
        this.code = code;
        this.description = description;
        this.order=order;
        this.type=type;
    }
    public String getCode() {
        return code;
    }
    public String getDescription() {
        return description;
    }
    public Integer getOrder() {
        return order;
    }
    public String getType() {
        return type;
    }
}
