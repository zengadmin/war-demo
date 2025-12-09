package com.rq.satellite.module.bq.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum WebsocketCodeEnum {
    STAGE_ROUND("stage_round", "推演回合阶段"),
    SEAT_ONLINE("seat-online", "席位在线状态"),
    MOVE_EFFECT("move_effect", "棋子机动路线"),
    START_DEDUCTION("start_deduction", "开始推演"),
    END_DEDUCTION("end_deduction", "结束推演"),
    CHESS_DEATH("chess_death", "棋子死亡"),
    WEAPON_ATTACK("weapon_attack", "轻/重武器武器攻击效果"),
    ARTILLERY_ATTACK("artillery_attack", "炮击效果"),
    SEARCH_CHESS("search_chess", "侦察棋子"),
    SEARCH_CHESS_DEL("search_chess_del", "删除侦察棋子"),
    PROCESS_REPORT("process_report", "战报信息"),
    ASSAULT("assault", "突击信息"),
    DIRECT_FIRE("direct_fire", "zy直瞄射击效果"),
    INDIRECT_FIRE("indirect_fire", "zy直瞄射击效果"),
    LONG_RANGE("long_range", "zy远程射击效果"),
    BOMBING_ATTACK("bombing_attack", "zy轰炸效果"),
    UAV_MONITOR("uav_monitor", "无人机监测效果")
    ;
    private final String code;
    private final String desc;
}
