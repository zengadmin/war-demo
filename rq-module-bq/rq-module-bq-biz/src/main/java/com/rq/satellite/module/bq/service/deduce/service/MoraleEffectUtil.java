package com.rq.satellite.module.bq.service.deduce.service;

import java.util.HashMap;
import java.util.Map;

public class MoraleEffectUtil {
    /**
     * 获取士气影响效果
     *
     * @param moraleLevel 士气等级
     * @return 士气效果对象
     */
    public static MoraleEffect getMoraleEffect(int moraleLevel) {
        // 如果士气等级超出预定义范围，取最接近的值
        if (moraleLevel > 0) {
            return MORALE_EFFECT_MAP.get(0); // 假设正士气按0处理或有其他逻辑
        }
        if (moraleLevel < -5) {
            return MORALE_EFFECT_MAP.get(-5);
        }
        return MORALE_EFFECT_MAP.get(moraleLevel);
    }

    /**
     * 士气效果内部类
     */
    public static class MoraleEffect {
        public final double combatValueMultiplier; // 战斗值乘数
        public final double mobilityMultiplier;    // 机动能力乘数

        public MoraleEffect(double combatValueMultiplier, double mobilityMultiplier) {
            this.combatValueMultiplier = combatValueMultiplier;
            this.mobilityMultiplier = mobilityMultiplier;
        }
    }

    // 士气影响数据表
    private static final Map<Integer, MoraleEffect> MORALE_EFFECT_MAP = new HashMap<>();

    static {
        MORALE_EFFECT_MAP.put(0, new MoraleEffect(1.0d, 1.0d));   // 0 -> 100% 战斗值, 100% 机动能力
        MORALE_EFFECT_MAP.put(-1, new MoraleEffect(0.9d, 1.0d));  // -1 -> 90% 战斗值, 100% 机动能力
        MORALE_EFFECT_MAP.put(-2, new MoraleEffect(0.7d, 1.0d));  // -2 -> 70% 战斗值, 100% 机动能力
        MORALE_EFFECT_MAP.put(-3, new MoraleEffect(0.5d, 0.8d));  // -3 -> 50% 战斗值, 80% 机动能力
        MORALE_EFFECT_MAP.put(-4, new MoraleEffect(0.3d, 0.5d));  // -4 -> 30% 战斗值, 50% 机动能力
        MORALE_EFFECT_MAP.put(-5, new MoraleEffect(0.0d, 0.02d)); // -5 -> 0% 战斗值, 2% 机动能力
    }
}
