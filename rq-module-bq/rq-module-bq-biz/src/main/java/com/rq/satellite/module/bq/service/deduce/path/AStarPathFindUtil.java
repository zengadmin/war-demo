package com.rq.satellite.module.bq.service.deduce.path;


import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonItem;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;

import java.util.*;

import static com.rq.satellite.module.bq.service.deduce.path.TerrainUtil.checkIndoorEntranceRule;
import static com.rq.satellite.module.bq.service.deduce.path.TerrainUtil.getMoveConsume;

public class AStarPathFindUtil {
    /**
     * A*寻路算法实现
     *
     * @param hexagonStartId 起点六角格编号（如001001）
     * @param hexagonEndId   终点六角格编号（如006006）
     * @param mapId          地图ID（zy=ZY表，zs=ZS表）
     * @param unitType       单位类型（1=车辆，2=人员，3=无人机，4=直升机）
     * @return 完整路径（List<Hexagon>），不可达返回空列表
     */
    public static List<Hexagon> aStarPathFind(String hexagonStartId, String hexagonEndId, Long mapId, String deductionType,int unitType) {
        // 1. 初始化起点和终点六角格
        Hexagon startHex = HexagonUtil.getHexagonByMap(hexagonStartId, mapId);
        Hexagon endHex = HexagonUtil.getHexagonByMap(hexagonEndId, mapId);

        // 2. 校验起点/终点是否可通行（若起点/终点禁止，则直接不可达）
        int startConsume = getMoveConsume(deductionType, startHex.getTerrainCode(), unitType);
        int endConsume = getMoveConsume(deductionType, endHex.getTerrainCode(), unitType);
        if (startConsume == Integer.MAX_VALUE || endConsume == Integer.MAX_VALUE) {
            return Collections.emptyList();
        }
        //  校验起点/终点是否可进入 人员棋子判断
        if (!checkIndoorEntranceRule(startHex.getTerrainCode(), endHex.getTerrainCode(), unitType)) {
            return Collections.emptyList();
        }

        // 3. 初始化A*算法的核心集合
        PriorityQueue<HexagonItem> openList = new PriorityQueue<>(Comparator.comparingInt(item -> item.getF())); // 待扩展节点（按f值排序）
        Map<String, HexagonItem> openMap = new HashMap<>(); // 快速查询openList中的节点（key=hexId）
        Map<String, HexagonItem> closeMap = new HashMap<>(); // 已扩展节点（避免重复处理）

        // 4. 将起点加入openList
        int startH = HexagonUtil.distanceBetweenHexNums(hexagonStartId, hexagonEndId);
        HexagonItem startItem = new HexagonItem(startHex, null, 0, startH);
        openList.add(startItem);
        openMap.put(startHex.getId(), startItem);

        // 5. 核心循环：扩展节点直到找到终点或openList为空
        while (!openList.isEmpty()) {
            // 5.1 取出openList中f值最小的节点
            HexagonItem currentItem = openList.poll();
            String currentHexId = currentItem.getHexagon().getId();
            openMap.remove(currentHexId);

            // 5.2 若当前节点是终点，回溯路径并返回
            if (currentHexId.equals(hexagonEndId)) {
                return backtrackPath(currentItem);
            }

            // 5.3 将当前节点加入closeList（标记为已处理）
            closeMap.put(currentHexId, currentItem);

            // 5.4 获取当前节点的所有相邻节点
            List<Hexagon> neighborHexs = HexagonUtil.getNeighborsHexagonNum(currentHexId, mapId);
            for (Hexagon neighborHex : neighborHexs) {
                String neighborHexId = neighborHex.getId();
                String currentTerrain = currentItem.getHexagon().getTerrainCode();
                String neighborTerrain = neighborHex.getTerrainCode();
                //
                if (!checkIndoorEntranceRule(currentTerrain, neighborTerrain, unitType)) {
                    continue; // 违反规则，跳过该节点
                }
                // 5.4.1 若相邻节点已处理（在closeList中），跳过
                if (closeMap.containsKey(neighborHexId)) {
                    continue;
                }
                // 5.4.2 校验相邻节点是否可通行（消耗为MAX_VALUE则禁止）
                int neighborConsume = getMoveConsume(deductionType, neighborHex.getTerrainCode(), unitType);
                if (neighborConsume == Integer.MAX_VALUE) {
                    continue;
                }
                // 5.4.3 计算相邻节点的g、h、f值
                int newG = currentItem.getG() + neighborConsume; // 新g值=当前g值+相邻节点消耗
                int newH = HexagonUtil.distanceBetweenHexNums(neighborHexId, hexagonEndId); // 新h值=相邻节点到终点的距离
                HexagonItem neighborItem = new HexagonItem(neighborHex, currentItem, newG, newH);

                // 5.4.4 若相邻节点不在openList中，加入openList
                if (!openMap.containsKey(neighborHexId)) {
                    openList.add(neighborItem);
                    openMap.put(neighborHexId, neighborItem);
                }
                // 5.4.5 若相邻节点已在openList中，但新g值更小（找到更优路径），更新节点信息
                else {
                    HexagonItem existingItem = openMap.get(neighborHexId);
                    if (newG < existingItem.getG()) {
                        // 移除旧节点（PriorityQueue不支持动态更新，需重新加入）
                        openList.remove(existingItem);
                        // 更新为更优的父节点和g/f值
                        existingItem.setParentItem(currentItem);
                        existingItem.setG(newG);
                        existingItem.setF(newG + newH);
                        // 重新加入openList
                        openList.add(existingItem);
                        openMap.put(neighborHexId, existingItem);
                    }
                }
            }
        }
        // 6. 循环结束仍未找到终点，返回空列表（不可达）
        return Collections.emptyList();
    }

    /**
     * 回溯路径：从终点节点回溯到起点，生成正向路径
     */
    private static List<Hexagon> backtrackPath(HexagonItem endItem) {
        List<Hexagon> path = new ArrayList<>();
        HexagonItem currentItem = endItem;
        // 从终点回溯到起点
        while (currentItem != null) {
            path.add(currentItem.getHexagon());
            currentItem = currentItem.getParentItem();
        }
        // 反转路径（从起点→终点）
        Collections.reverse(path);
        return path;
    }
    public static void main(String[] args) {
        String startId = "001001";
        String endId = "006006";
        Long mapId = 1L;
        int unitType = 1;
        String deductionType = "zs";

        // 执行A*寻路
        List<Hexagon> path = aStarPathFind(startId, endId, mapId, deductionType, unitType);

        // 输出结果
        if (path.isEmpty()) {
            System.out.println("路径不可达，返回空列表");
        } else {
            System.out.println("完整路径（共" + path.size() + "个六角格）：");
            for (int i = 0; i < path.size(); i++) {
                Hexagon hex = path.get(i);
                System.out.printf("第%d步：六角格编号=%s，地形=%s%n",
                        i + 1, hex.getId(), hex.getTerrainCode());
            }
        }
    }
}
