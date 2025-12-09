package com.rq.satellite.module.bq.service.deduce.effect;

import lombok.Data;

import java.util.Map;

@Data
public class UavMonitorEffectDTO extends BaseEffect{
    /**
     * 检测到的fs 数据
     */
    private Map<String, Double> monitorData;
}
