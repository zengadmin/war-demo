package com.rq.satellite.module.bq.service.deduce.hexagon;


import cn.hutool.cache.Cache;
import cn.hutool.cache.CacheUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.rq.satellite.module.bq.controller.admin.map.vo.ChessboardMapVO;
import com.rq.satellite.module.bq.enums.ChessMapConstants;
import com.rq.satellite.module.bq.enums.TerrainEnum;
import com.rq.satellite.module.bq.service.map.IChessboardMapService;

import java.util.*;

public class HexagonUtil {

    /**
     * LFU缓存，用于缓存地图的地形数据，最多同时缓存100个地图
     */
    private static final Cache<Long, Map<String, String>> LFU_CACHE = CacheUtil.newLFUCache(100);
    private static final IChessboardMapService chessboardMapService = SpringUtil.getBean(IChessboardMapService.class);

    /**
     * 获取六角格地形代码,性能优化版，增加本地缓存从1ms降到几乎为0ms
     *
     * @param hexNum 六角格编号
     * @param mapId  地图ID
     * @return 地形代码
     */
    private static String getTerrainCode(String hexNum, Long mapId) {
        if (LFU_CACHE.containsKey(mapId)) {
            return Optional.ofNullable(LFU_CACHE.get(mapId).get(hexNum)).orElse(TerrainEnum.ZS_PD.getCode());
        }
        if (hexNum == null || mapId == null) {
            return TerrainEnum.ZS_PD.getCode();
        }
        ChessboardMapVO map = chessboardMapService.selectChessboardMapById(mapId);
        List<Map<String, Object>> mapData = map.getMap();
        Map<String, String> terrainCodeMap = new HashMap<>(mapData.size());
        mapData.forEach(item -> {
            terrainCodeMap.put(item.get(ChessMapConstants.HEX_ID).toString(), item.get(ChessMapConstants.TERRAIN).toString());
        });
        LFU_CACHE.put(mapId, terrainCodeMap);

        return Optional.ofNullable(terrainCodeMap.get(hexNum)).orElse(TerrainEnum.ZS_PD.getCode());
    }


    /**
     *
     * @param hexNum 六角格编号
     * @param mapId  地图ID
     * @return
     */
    public static Hexagon getHexagonByMap(String hexNum, Long mapId) {
        String terrainCode = getTerrainCode(hexNum, mapId);
        return new Hexagon().setId(hexNum).setTerrainCode(terrainCode);
    }

    /**
     * 获取六角格的周围6个六角格
     *
     * @param hexNum
     * @param mapId
     * @return
     */
    public static List<Hexagon> getNeighborsHexagonNum(String hexNum, Long mapId) {
        List<Hexagon> list = new ArrayList<Hexagon>();
        //TODO 获取六角格的周围6个六角格
        // 不包含编号为负数的六角格，当前六角格编号规则不支持负数
        List<HexGrid.Hex> hexList = HexGrid.getNeighborWithoutNegativeCoords(hexNum);
        for (HexGrid.Hex hex : hexList) {
            Hexagon hexagon = new Hexagon();
            hexagon.setId(hex.toHexId());
            hexagon.setTerrainCode(getTerrainCode(hexNum, mapId));
            list.add(hexagon);
        }
        return list;
    }

    /**
     * 获取两个六角格之间的距离
     *
     * @param hexNumA
     * @param hexNumB
     * @return
     */
    public static int distanceBetweenHexNums(String hexNumA, String hexNumB) {
        //TODO 计算两个六角格之间的距离
        return HexGrid.cubeDistance(hexNumA, hexNumB);
    }

    /**
     * 获取两个六角格之间连线的所有六角格
     *
     * @param hexNumA
     * @param hexNumB
     * @return
     */
    public static List<Hexagon> hexagonBetweenHexNums(String hexNumA, String hexNumB) {
        List<Hexagon> list = new ArrayList<Hexagon>();
        //TODO 获取两个六角格之间连线的所有六角格
        // 包含hexNumA 和 hexNumB
        if (hexNumA.equals(hexNumB)) {
            list.add(new Hexagon().setId(hexNumA));
            return list;
        }
        List<HexGrid.Cube> cubeList = HexGrid.cubeLinedraw(hexNumA, hexNumB);
        for (HexGrid.Cube cube : cubeList) {
            Hexagon hexagon = new Hexagon();
            HexGrid.Hex hex = HexGridConverter.cubeToOddOffset(cube);
            hexagon.setId(hex.toHexId());
            list.add(hexagon);
        }
        return list;
    }


    /**
     * 根据当前六角格和指定距离，返回所有环绕的六角格,不含负数编号的格子
     *
     * @param hexNum   六角格编号
     * @param distance 距离
     * @return 环绕的六角格
     */
    public static List<Hexagon> getRegionCube(String hexNum, int distance) {
        List<Hexagon> list = new ArrayList<>();
        List<String> regionCube = HexGrid.getRegionCubeWithoutNegative(hexNum, distance);
        for (String cube : regionCube) {
            Hexagon hexagon = new Hexagon();
            hexagon.setId(cube);
            list.add(hexagon);
        }
        return list;
    }


    public static void clearCache(Long mapId) {
        if (mapId == null) {
            return;
        }
        LFU_CACHE.remove(mapId);
    }

    public static void clearCache() {
        LFU_CACHE.clear();
    }

}
