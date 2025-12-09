package com.rq.satellite.module.bq.service.deduce.hexagon;

import lombok.Data;


@Data
public class HexagonItem {
    private Hexagon hexagon;
    /** 父节点（用于回溯路径） */
    private HexagonItem parentItem;
    /** 实际代价：起点到当前节点的消耗 */
    private int g;
    /** 预估代价：当前节点到终点的直线距离 */
    private int h;
    /** 总代价：f = g + h */
    private int f;
    /** 构造方法：初始化时计算f值 */
    public HexagonItem(Hexagon hexagon, HexagonItem parentItem, int g, int h) {
        this.hexagon = hexagon;
        this.parentItem = parentItem;
        this.g = g;
        this.h = h;
        this.f = g + h;
    }
}
