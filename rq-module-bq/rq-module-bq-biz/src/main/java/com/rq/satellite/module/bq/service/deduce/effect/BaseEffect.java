package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

@Data
public abstract class BaseEffect {

    /**
     * 攻击类型
     */
    private String attackType;
}
