package com.rq.satellite.module.bq.service.deduce.path;

import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.enums.TerrainEnum;

import java.util.HashMap;
import java.util.Map;

public class TerrainUtil {
    // ==================== 1. 地形-消耗映射表 ====================
    /**
     * ZY机动消耗表：key=地形代码，value=[车辆,人员,无人机,直升机]消耗
     */
    private static final Map<String, int[]> ZY_CONSUME_MAP;
    /**
     * ZS机动消耗表：key=地形代码，value=[车辆,人员,无人机]消耗（ZS无直升机）
     */
    private static final Map<String, int[]> ZS_CONSUME_MAP;

    //TODO 地形编码替换
    static {
        // 初始化ZY消耗表
        ZY_CONSUME_MAP = new HashMap<>();
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_PD.getCode(), new int[]{2, 1, 1, 1});
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_SD.getCode(), new int[]{Integer.MAX_VALUE, 1, 1, 1}); // 禁止用MAX_VALUE表示
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_GL.getCode(), new int[]{1, 1, 1, 1});
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_XL.getCode(), new int[]{2, 1, 1, 1});
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_JMD.getCode(), new int[]{2, 1, 1, 1});
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_QQD.getCode(), new int[]{Integer.MAX_VALUE, 2, 1, 1});
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_DY.getCode(), new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, 1, 1});
        ZY_CONSUME_MAP.put(TerrainEnum.ZY_SY.getCode(), new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, 1, 1});

        // 初始化ZS消耗表
        ZS_CONSUME_MAP = new HashMap<>();
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_PD.getCode(), new int[]{2, 1, 1});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_CD.getCode(), new int[]{4, 2, 1});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_DL.getCode(), new int[]{1, 1, 1});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_JZBY.getCode(), new int[]{Integer.MAX_VALUE, 2, 1});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_JZBY_SCSS.getCode(), new int[]{Integer.MAX_VALUE, 2, 1});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_JZBY_CCSS.getCode(), new int[]{Integer.MAX_VALUE, 2, 1});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_PTSN.getCode(), new int[]{Integer.MAX_VALUE, 1, Integer.MAX_VALUE});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_PTSN_SCSS.getCode(), new int[]{Integer.MAX_VALUE, 1, Integer.MAX_VALUE});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_PTSN_CCSS.getCode(), new int[]{Integer.MAX_VALUE, 1, Integer.MAX_VALUE});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_JGSN.getCode(), new int[]{Integer.MAX_VALUE, 1, Integer.MAX_VALUE});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_FWRK.getCode(), new int[]{Integer.MAX_VALUE, 1, Integer.MAX_VALUE});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_SY.getCode(), new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, 1});
        ZS_CONSUME_MAP.put(TerrainEnum.ZS_WQ.getCode(), new int[]{Integer.MAX_VALUE, 4, 1});
    }

    /**
     * 根据地图类型、地形代码、单位类型，获取机动消耗（禁止通行返回MAX_VALUE）
     */
    public static int getMoveConsume(String deductionType, String terrainCode, int unitType) {
        Map<String, int[]> consumeMap = DeductionTypeEnum.ZY.getCode().equals(deductionType) ? ZY_CONSUME_MAP : ZS_CONSUME_MAP;
        int[] consumes = consumeMap.getOrDefault(terrainCode, new int[]{Integer.MAX_VALUE});

        // 校验单位类型合法性（1=车辆，2=人员，3=无人机，4=直升机）
        if (unitType < 1 || unitType > 4) {
            return Integer.MAX_VALUE;
        }

        // ZS地图无直升机（unitType=4），直接禁止
        if (DeductionTypeEnum.ZS.getCode().equals(deductionType) && unitType == 4) {
            return Integer.MAX_VALUE;
        }

        // 索引=单位类型-1（数组从0开始），若索引越界则禁止
        int index = unitType - 1;
        return (index < consumes.length) ? consumes[index] : Integer.MAX_VALUE;
    }

    /**
     * 校验“房屋入口与室内互通”规则
     *
     * @param currentTerrain 当前节点地形（前驱地形）
     * @param nextTerrain    下一个节点地形（目标地形）
     * @param unitType       单位类型（仅人员需校验）
     * @return true=符合规则，false=违反规则
     */
    public static boolean checkIndoorEntranceRule(String currentTerrain, String nextTerrain, int unitType) {
        // 仅人员（unitType=2）涉及室内/房屋入口规则，其他单位无需校验
        if (unitType != 2) {
            return true;
        }

        // 定义核心地形标识：判断是否为室内（普通/坚固）、是否为房屋入口
        boolean isCurrentIndoor = "普通室内".equals(currentTerrain) || "坚固室内".equals(currentTerrain);
        boolean isNextIndoor = "普通室内".equals(nextTerrain) || "坚固室内".equals(nextTerrain);
        boolean isCurrentEntrance = "房屋入口".equals(currentTerrain);
        boolean isNextEntrance = "房屋入口".equals(nextTerrain);

        // 规则1：禁止房屋入口→房屋入口的移动
        if (isCurrentEntrance && isNextEntrance) {
            return false; // 房屋入口之间不可通行，违反规则
        }

        // 规则2：进入室内（next是室内）的合法来源仅2种：房屋入口、其他室内
        if (isNextIndoor) {
            // 若进入室内的来源不是“房屋入口”也不是“其他室内”，则违反规则
            if (!isCurrentEntrance && !isCurrentIndoor) {
                return false;
            }
        }

        // 规则3：从室内出发（current是室内）的合法去向仅2种：房屋入口、其他室内
        if (isCurrentIndoor) {
            // 若从室内出发的去向不是“房屋入口”也不是“其他室内”，则违反规则
            if (!isNextEntrance && !isNextIndoor) {
                return false;
            }
        }
        // 其他场景
        return true;
    }
}
