package com.rq.satellite.module.bq.engine.service.impl;

import com.rq.satellite.module.bq.engine.cache.DeductionCacheServiceImpl;
import com.rq.satellite.module.bq.engine.enums.StageEnum;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.StageCacheDTO;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class StageRoundServiceImpl implements StageRoundService {
    @Resource
    private DeductionCacheServiceImpl deductionCacheService;

    /**
     * 获取当前进行中的推演
     *
     * @param processId
     * @return
     */
    @Override
    public DeductionCacheDTO getCurrentDeduction(Long processId, String deductionType) {
        return deductionCacheService.getDeduction(processId, deductionType);
    }

    /**
     * 获取当前进行中的回合
     *
     * @param processId
     * @return
     */
    @Override
    public RoundCacheDTO getCurrentRound(Long processId, String deductionType) {
        DeductionCacheDTO deduction = this.getCurrentDeduction(processId, deductionType);
        if (deduction == null) {
            return null;
        }
        return deduction.getCurrentRound();
    }

    @Override
    public void updateCurrentRound(Long processId, String deductionType, RoundCacheDTO round) {
        DeductionCacheDTO deduction = this.getCurrentDeduction(processId, deductionType);
        deduction.getRounds().set(deduction.getCurrentRoundIndex(), round);
        deductionCacheService.updateDeduction(processId, deductionType, deduction);
    }

    /**
     * 获取当前进行中的阶段
     *
     * @param processId
     * @return
     */
    @Override
    public StageCacheDTO getCurrentStage(Long processId, String deductionType) {
        DeductionCacheDTO deduction = this.getCurrentDeduction(processId, deductionType);
        if (deduction == null) {
            return null;
        }
        RoundCacheDTO currentRound = deduction.getCurrentRound();
        if (currentRound == null) {
            return null;
        }
        return currentRound.getCurrentStage();
    }

    /**
     * 向回合添加阶段
     *
     * @param round     回合对象
     * @param stageEnum 阶段类型
     * @param sequence  阶段序号
     * @return 添加的阶段
     */
    @Override
    public StageCacheDTO addStageToRound(RoundCacheDTO round, StageEnum stageEnum, int sequence) {
        StageCacheDTO stage = new StageCacheDTO(round.getRoundId(), round.getDeductionType(), stageEnum, sequence);
        round.getStages().add(stage);
        return stage;
    }

    /**
     * 初始化战术推演回合的阶段
     */
    @Override
    public void initializeZsRoundStages(RoundCacheDTO round) {
        addStageToRound(round, StageEnum.ZS_COMMAND, 1);
        addStageToRound(round, StageEnum.ZS_DISPLAY, 2);
    }

    /**
     * 初始化战役推演回合的阶段
     */
    @Override
    public void initializeZyRoundStages(RoundCacheDTO round) {
        addStageToRound(round, StageEnum.ZY_COMMAND, 1);
        addStageToRound(round, StageEnum.ZY_DISPLAY, 2);
    }
}
