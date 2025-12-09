package com.rq.satellite.module.bq.controller.admin.scenario.vo.fs;

import lombok.Data;

import java.io.Serializable;

@Data
public class FileItemVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 地图类型
     */
    private String mapType;

    /**
     * fs文件id
     */
    private Long id;

    /**
     * 小时
     */
    private Double hour;
}
