package com.rq.satellite.module.bq.service.deduce.dto;

import lombok.Data;

import java.util.List;

@Data
public class BasePush {
    /**
     * 进程id
     */
    private Long processId;
    /**
     * 席位类型
     */
    private String mapType;
    /**
     * 阵营列表
     */
    private List<String> campCodeList;
     /**
     * 席位id列表
     */
    private List<Long> seatIdListList;
}
