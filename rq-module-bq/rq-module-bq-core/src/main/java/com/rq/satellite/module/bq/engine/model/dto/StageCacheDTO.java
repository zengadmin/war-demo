package com.rq.satellite.module.bq.engine.model.dto;


import com.rq.satellite.module.bq.engine.enums.StageStatus;
import com.rq.satellite.module.bq.engine.enums.StageEnum;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 阶段缓存数据对象
 * 存储单个阶段的信息和状态，包含双方的操作命令
 */
@Data
public class StageCacheDTO {
    public StageCacheDTO() {
    }

    // 阶段ID
    private String stageId;
    // 所属回合ID
    private String roundId;
    // 所属推演类型
    private String deductionType;
    // 阶段类型
    private StageEnum stageEnum;
    // 阶段序号
    private int sequence;
    // 阶段状态
    private StageStatus status = StageStatus.RED_OPERATING;
    // 当前操作方（RED或BLUE）
    private String currentOperator;
    // 红方是否已确认
    private boolean redConfirmed = false;
    // 蓝方是否已确认
    private boolean blueConfirmed = false;
/*    // 阶段开始时间
    private LocalDateTime startTime;
    // 阶段结束时间
    private LocalDateTime endTime;*/
    // 存储双方的操作命令，key为命令ID，value为命令内容
    private Map<String, Object> commands = new HashMap<>();

    public StageCacheDTO(String roundId, String deductionType, StageEnum stageEnum, int sequence) {
        this.stageId = stageEnum.getCode();
        this.roundId = roundId;
        this.deductionType = deductionType;
        this.stageEnum = stageEnum;
        this.sequence = sequence;
    }

    /**
     * 检查阶段是否可以完成（双方都已确认）
     *
     * @return 是否可以完成
     */
    public boolean canComplete() {
        return redConfirmed && blueConfirmed;
    }
}
    