package com.rq.satellite.module.bq.service.deduce.service.impl;

import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.service.deduce.service.FirePowerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class FirePowerServiceImpl implements FirePowerService {
    private static final Map<String, int[]> LIGHT_FIREPOWER_TABLE = new HashMap<String, int[]>() {{
        put("步兵", new int[]{10, 9, 7, 6});
        put("摩步", new int[]{12, 11, 9, 7, 4, 3, 2});
        put("机步", new int[]{9, 9, 8, 8, 7, 6, 5, 2});
        put("装甲", new int[]{10, 9, 7, 6});
        put("炮兵", new int[]{6, 6, 5, 5, 4, 3, 1});
    }};

    private static final int[][] LIGHT_RANGE_INTERVALS = {{0, 3}, {4, 6}, {7, 13}, {14, 26}, {27, 40}, {41, 53}, {54, 67}, {68, 100}};

    @Override
    public Integer getLightBaseFirepower(ChessEntityVO attackerProps, int distance) {
        String attackerType = attackerProps.getType();
        int[] firepowerArray = LIGHT_FIREPOWER_TABLE.get(attackerType);
        if (firepowerArray == null) {
            log.warn("不支持的攻击方类型: {}", attackerType);
            return 0;
        }

        int baseFirepower = 0;
        for (int i = 0; i < LIGHT_RANGE_INTERVALS.length; i++) {
            int[] interval = LIGHT_RANGE_INTERVALS[i];
            if (distance >= interval[0] && distance <= interval[1]) {
                if (i < firepowerArray.length) {
                    baseFirepower = firepowerArray[i];
                }
                break;
            }
        }
        return baseFirepower;
    }

    @Override
    public Integer getHeavyBaseFirepower(ChessEntityVO attackerProps, int distance) {
        String attackerType = attackerProps.getType();
        int[] firepowerArray = LIGHT_FIREPOWER_TABLE.get(attackerType);
        if (firepowerArray == null) {
            log.warn("不支持的攻击方类型: {}", attackerType);
            return 0;
        }

        int baseFirepower = 0;
        for (int i = 0; i < LIGHT_RANGE_INTERVALS.length; i++) {
            int[] interval = LIGHT_RANGE_INTERVALS[i];
            if (distance >= interval[0] && distance <= interval[1]) {
                if (i < firepowerArray.length) {
                    baseFirepower = firepowerArray[i];
                }
                break;
            }
        }
        return baseFirepower;
    }
}
