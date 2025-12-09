package com.rq.satellite.module.bq.engine.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rq.satellite.module.bq.engine.constants.DeduceConstants;
import com.rq.satellite.module.bq.engine.enums.RoundStatus;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 推演缓存数据对象
 * 存储整个推演的信息和状态，包含多个回合
 */
@Data
public class DeductionCacheDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long processId;
    // 推演类型
    private String deductionType;
    // 推演类型
    private DeductionTypeEnum type;
    // 推演状态
    private String status;
    // 推演开始时间
    private LocalDateTime startTime;
    // 推演结束时间
    private LocalDateTime endTime;
    // 包含的回合列表
    private List<RoundCacheDTO> rounds = new ArrayList<>();
    // 当前回合索引
    private int currentRoundIndex = -1;

    private Integer maxRound=1;


    public DeductionCacheDTO() {

    }

    public DeductionCacheDTO(Long processId, Integer maxRound,LocalDateTime startTime, DeductionTypeEnum type) {
        this.processId = processId;
        this.maxRound=maxRound;
        this.deductionType = type.getCode();
        this.type = type;
        this.status = DeduceConstants.DeduceStatus.STATUS_NOT_STARTED;
        //TODO 想定时间
        this.startTime = startTime;
    }

    /**
     * 获取当前进行中的回合
     *
     * @return 当前回合，如果没有则返回null
     */
    @JsonIgnore
    public RoundCacheDTO getCurrentRound() {
        if (currentRoundIndex >= 0 && currentRoundIndex < rounds.size()) {
            return rounds.get(currentRoundIndex);
        }
        return null;
    }

    /**
     * 添加新回合
     *
     * @return 新创建的回合
     */
    public RoundCacheDTO addNewRound() {
        int roundNumber = rounds.size() + 1;
        //推演时长 单位分钟
        int duration = type == DeductionTypeEnum.ZY ? 30 : 6;
        String roundId = String.valueOf(roundNumber);
        RoundCacheDTO newRound = new RoundCacheDTO(roundId,this.deductionType, roundNumber, duration);
        rounds.add(newRound);
        return newRound;
    }

    /**
     * 检查是否有下一回合
     *
     * @return 是否有下一回合
     */
    public boolean hasNextRound() {
        return currentRoundIndex + 1 < rounds.size();
    }

    /**
     * 推进到下一回合
     *
     * @return 新的当前回合，如果没有则返回null
     */
    public RoundCacheDTO nextRound() {
        if (hasNextRound()) {
            // 标记当前回合为已完成
            RoundCacheDTO prevCurrentRound = getCurrentRound();
            if (getCurrentRound() != null) {
                prevCurrentRound.setStatus(RoundStatus.COMPLETED);
                prevCurrentRound.setEndTime(LocalDateTime.now());
            }
            currentRoundIndex++;
            RoundCacheDTO newRound = getCurrentRound();
            newRound.setStatus(RoundStatus.IN_PROGRESS);
            if (prevCurrentRound != null){
                newRound.setStartTime(prevCurrentRound.getEndTime());
            }
            return newRound;
        }
        return null;
    }
    //是否超过最大回合数
    public boolean isOverMaxRound() {
        return currentRoundIndex >= maxRound;
    }
}
    