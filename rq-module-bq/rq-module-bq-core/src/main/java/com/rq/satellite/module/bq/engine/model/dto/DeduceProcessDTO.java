package com.rq.satellite.module.bq.engine.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 推演过程DTO
 * 用于存储推演的当前状态和进度
 */
@Data
public class DeduceProcessDTO implements Serializable {
    /**
     * 推演过程ID
     */
    private Long processId;
    /**
     * 推演ID  zs或者zy
     */
    private String deductionType;
    /**
     * 阵营类型
     */
    private String campType;
    /**
     * 最大回合数
     */
    private Integer maxRound;

    private LocalDateTime startTime;
}
