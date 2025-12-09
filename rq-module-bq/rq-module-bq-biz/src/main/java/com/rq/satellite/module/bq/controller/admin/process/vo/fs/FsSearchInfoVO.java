package com.rq.satellite.module.bq.controller.admin.process.vo.fs;

import lombok.Data;

import java.util.Map;

@Data
public class FsSearchInfoVO {

    private Map<String, Double> fsData;

    /**
     * fs数据最小值
     */
    private Double minValue;

    /**
     * fs数据最大值
     */
    private Double maxValue;
}
