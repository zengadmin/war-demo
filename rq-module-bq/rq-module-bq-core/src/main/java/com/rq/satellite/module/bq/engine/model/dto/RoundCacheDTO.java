package com.rq.satellite.module.bq.engine.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rq.satellite.module.bq.engine.enums.RoundStatus;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 回合缓存数据对象
 * 存储单个回合的信息和状态，包含多个阶段
 */
@Data
public class RoundCacheDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    public RoundCacheDTO() {
    }

    // 回合ID
    private String roundId;
    // 推演类型（ZY或ZS）
    private String deductionType;
    // 回合编号
    private int roundNumber;
    // 回合持续时间（分钟）
    private int duration;
    // 回合状态
    private RoundStatus status = RoundStatus.PREPARING;
    // 回合开始时间
    private LocalDateTime startTime;
    // 回合结束时间
    private LocalDateTime endTime;
    // 包含的阶段列表
    private List<StageCacheDTO> stages = new ArrayList<>();
    // 当前阶段索引
    private int currentStageIndex = -1;

    public RoundCacheDTO(String roundId, String deductionType, int roundNumber, int duration) {
        this.roundId = roundId;
        this.deductionType = deductionType;
        this.roundNumber = roundNumber;
        this.duration = duration;
    }

    /**
     * 获取当前进行中的阶段
     *
     * @return 当前阶段，如果没有则返回null
     */
    @JsonIgnore
    public StageCacheDTO getCurrentStage() {
        if (currentStageIndex >= 0 && currentStageIndex < stages.size()) {
            return stages.get(currentStageIndex);
        }
        return null;
    }

    /**
     * 检查是否有下一阶段
     *
     * @return 是否有下一阶段
     */
    public boolean hasNextStage() {
        return currentStageIndex + 1 < stages.size();
    }

    /**
     * 推进到下一阶段
     *
     * @return 新的当前阶段，如果没有则返回null
     */
    public StageCacheDTO nextStage() {
        if (hasNextStage()) {
            currentStageIndex++;
            return getCurrentStage();
        }
        return null;
    }
}
    