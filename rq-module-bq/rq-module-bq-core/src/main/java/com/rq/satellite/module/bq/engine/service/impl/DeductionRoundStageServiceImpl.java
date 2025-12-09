package com.rq.satellite.module.bq.engine.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.rq.satellite.framework.common.exception.ServerException;
import com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil;
import com.rq.satellite.module.bq.engine.cache.service.DeductionCacheService;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdExecuteService;
import com.rq.satellite.module.bq.engine.constants.DeduceConstants;
import com.rq.satellite.module.bq.engine.enums.RoundStatus;
import com.rq.satellite.module.bq.engine.enums.StageStatus;
import com.rq.satellite.module.bq.engine.enums.StageEnum;
import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.StageCacheDTO;
import com.rq.satellite.module.bq.engine.service.DeductionRoundStageService;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import com.rq.satellite.module.bq.enums.CampEnum;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.enums.ErrorCodeConstants;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 推演服务实现类
 * 实现推演系统的核心业务逻辑
 */
@Service
public class DeductionRoundStageServiceImpl implements DeductionRoundStageService {

    @Resource
    private DeductionCacheService deductionCacheService;
    @Resource
    private StageRoundService stageRoundService;
    @Resource
    private CmdExecuteService cmdExecuteService;


    @Override
    public void createDeduction(DeduceProcessDTO deduceProcess) {
        //创建两个推演的缓存
        deductionCacheService.initDeduction(deduceProcess.getProcessId(), deduceProcess.getMaxRound() * 5,deduceProcess.getStartTime(), DeductionTypeEnum.ZS);
        deductionCacheService.initDeduction(deduceProcess.getProcessId(), deduceProcess.getMaxRound(), deduceProcess.getStartTime(),DeductionTypeEnum.ZY);
    }


    @Override
    public void startDeduction(DeduceProcessDTO deduceProcessDTO) {
        this.startDeduction(deduceProcessDTO.getProcessId(), DeductionTypeEnum.ZS.getCode());
        this.startDeduction(deduceProcessDTO.getProcessId(), DeductionTypeEnum.ZY.getCode());
    }

    private void startDeduction(Long processId, String deductionType) {
        DeductionCacheDTO deduction = deductionCacheService.getDeduction(processId, deductionType);
        if (deduction == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR,"推演不存在");
        }
        //初始化推演
        this.initializeDeduction(deduction.getProcessId(), deduction.getDeductionType());
        // 重新获取推演数据，否则initializeDeduction保存了的数据会被覆盖
        deduction = deductionCacheService.getDeduction(processId, deductionType);
        deduction.setStatus(DeduceConstants.DeduceStatus.STATUS_RUNNING);
        //缓存数据
        deductionCacheService.updateDeduction(deduction.getProcessId(), deduction.getDeductionType(), deduction);
    }

    @Override
    public DeductionCacheDTO confirmStageCompletion(DeduceProcessDTO deduceProcessDTO) {
        DeductionCacheDTO deduction = stageRoundService.getCurrentDeduction(deduceProcessDTO.getProcessId(), deduceProcessDTO.getDeductionType());
        if (deduction == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR,"推演不存在");
        }
        // 当前回合
        RoundCacheDTO currentRound = deduction.getCurrentRound();
        if (currentRound == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR,"回合不存在");
        }
        // 当前阶段
        StageCacheDTO stage = currentRound.getCurrentStage();
        if (stage == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR,"阶段不存在");
        }
        // 标记确认状态
        if (CampEnum.RED.getCode().equals(deduceProcessDTO.getCampType())) {
            stage.setRedConfirmed(true);
        } else if (CampEnum.BLUE.getCode().equals(deduceProcessDTO.getCampType())) {
            stage.setBlueConfirmed(true);
        }
        deductionCacheService.updateDeduction(deduction.getProcessId(), deduction.getDeductionType(), deduction);
        return deduction;
    }

    @Override
    public Boolean executeZsStage(DeductionCacheDTO deduction) {
        RoundCacheDTO currentRound = deduction.getCurrentRound();
        StageCacheDTO stage = currentRound.getCurrentStage();
        // 检查是否双方都已确认
        Boolean allConfirmed = stage.canComplete();
        if (allConfirmed) {
            stage.setStatus(StageStatus.COMPLETED);
            //结束时间添加5分钟
           // stage.setEndTime(currentRound.getStartTime().plusMinutes(5));
            // 检查是否有下一阶段
            if (currentRound.hasNextStage()) {
                // 推进到下一阶段 即裁决显示阶段
                StageCacheDTO nextStage = currentRound.nextStage();
                nextStage.setStatus(StageStatus.RED_OPERATING);
                nextStage.setCurrentOperator(getFirstPlayer());
             //   nextStage.setStartTime(LocalDateTime.now());
                deductionCacheService.updateDeduction(deduction.getProcessId(), deduction.getDeductionType(), deduction);
            }
        }
        return allConfirmed;
    }

    @Override
    public void gmSwitchStage(DeduceProcessDTO deduceProcessDTO) {
        // 查找回合
        DeductionCacheDTO deduction = stageRoundService.getCurrentDeduction(deduceProcessDTO.getProcessId(), deduceProcessDTO.getDeductionType());
        if (deduction == null) {
            throw new IllegalArgumentException("未找到包含该回合的推演");
        }
        RoundCacheDTO round = deduction.getCurrentRound();
        if (round == null) {
            throw new IllegalArgumentException("回合不存在");
        }
        // 标记当前阶段为已完成
        StageCacheDTO currentStage = round.getCurrentStage();
        if (currentStage != null) {
            currentStage.setRedConfirmed(true);
            currentStage.setBlueConfirmed(true);
            currentStage.setStatus(StageStatus.COMPLETED);
           // currentStage.setEndTime(LocalDateTime.now());
        }
        deductionCacheService.updateDeduction(deduction.getProcessId(), deduction.getDeductionType(), deduction);
        // 推进到下一阶段
        if (round.hasNextStage()) {
            StageCacheDTO nextStage = round.nextStage();
            nextStage.setStatus(StageStatus.RED_OPERATING);
            nextStage.setCurrentOperator(getFirstPlayer());
          //  nextStage.setStartTime(LocalDateTime.now());
            // 保存数据
            deductionCacheService.updateDeduction(deduction.getProcessId(), deduction.getDeductionType(), deduction);
        } else {
            completeRoundAndProceed(deduction, round);
        }
    }

    @Override
    public void gmSwitchRound(DeduceProcessDTO deduceProcessDTO) {
        DeductionCacheDTO deduction = stageRoundService.getCurrentDeduction(deduceProcessDTO.getProcessId(), deduceProcessDTO.getDeductionType());
        if (deduction == null) {
            throw new IllegalArgumentException("推演不存在");
        }
        // 结束当前回合
        RoundCacheDTO currentRound = deduction.getCurrentRound();
        if (currentRound != null) {
            currentRound.setStatus(RoundStatus.COMPLETED);
            currentRound.setEndTime(currentRound.getStartTime().plusMinutes(5));

            // 标记所有阶段为已完成
            for (StageCacheDTO stage : currentRound.getStages()) {
                if (stage.getStatus() != StageStatus.COMPLETED) {
                    stage.setRedConfirmed(true);
                    stage.setBlueConfirmed(true);
                    stage.setStatus(StageStatus.COMPLETED);
                //    stage.setEndTime(LocalDateTime.now());
                }
            }
        }
        deductionCacheService.updateDeduction(deduceProcessDTO.getProcessId(), deduction.getDeductionType(), deduction);
        // 创建并推进到下一回合
        startNextRound(deduction);
    }


    /**
     * 完成当前回合并处理后续逻辑
     */
    @Override
    public void completeRoundAndProceed(DeductionCacheDTO deduction, RoundCacheDTO round) {

        // 检查是否是战术推演，且刚好完成了5个回合
        if (DeductionTypeEnum.ZS.equals(deduction.getType()) && (deduction.getCurrentRoundIndex() + 1) % 5 == 0) {
            // 获取关联的战役推演
            DeductionCacheDTO zyDeduction = deductionCacheService.getDeduction(deduction.getProcessId(), DeductionTypeEnum.ZY.getCode());
            // TODO  战役红方双方是否阶段确认，这里假定双方都已经确认
            StageCacheDTO currentStage = zyDeduction.getCurrentRound().getCurrentStage();
            currentStage.setRedConfirmed(true);
            currentStage.setBlueConfirmed(true);
            if (currentStage.canComplete()) {
                RoundCacheDTO currentRound = zyDeduction.getCurrentRound();
                // 推进到下一阶段 即裁决显示阶段
                StageCacheDTO nextStage = currentRound.nextStage();
                nextStage.setStatus(StageStatus.RED_OPERATING);
                nextStage.setCurrentOperator(getFirstPlayer());
               // nextStage.setStartTime(LocalDateTime.now());
                deductionCacheService.updateDeduction(deduction.getProcessId(), deduction.getDeductionType(), deduction);
                //  1, 获取战役推演当前回合，当前阶段的命令进行裁决
              //  cmdExecuteService.execute(zyDeduction.getProcessId(), zyDeduction.getDeductionType(), round.getRoundId());
                // 2,创建并推进到下一回合
                RoundCacheDTO newRound = zyDeduction.addNewRound();
                // 3,初始化新回合的阶段
                stageRoundService.initializeZyRoundStages(newRound);
                zyDeduction.nextRound();
                // 4,启动新回合的第一个阶段
                startFirstStage(newRound);
                // 5, 更新战役推演缓存
                deductionCacheService.updateDeduction(deduction.getProcessId(), zyDeduction.getDeductionType(), zyDeduction);
            }
        }
    }

    @Override
    public void startNextRound(DeductionCacheDTO deduction) {
        // 创建并推进到下一回合
        RoundCacheDTO newRound = deduction.addNewRound();
        // 初始化新回合的阶段
        stageRoundService.initializeZsRoundStages(newRound);
        deduction.nextRound();
        // 启动新回合的第一个阶段
        startFirstStage(newRound);
        //更新战术推演缓存
        deductionCacheService.updateDeduction(deduction.getProcessId(), deduction.getDeductionType(), deduction);
    }

    /**
     * 启动回合的第一个阶段
     */
    @Override
    public void startFirstStage(RoundCacheDTO round) {
        round.setCurrentStageIndex(0);
        StageCacheDTO firstStage = round.getCurrentStage();
        if (firstStage != null) {
            firstStage.setStatus(StageStatus.RED_OPERATING);
            firstStage.setCurrentOperator(getFirstPlayer());
            //firstStage.setStartTime(LocalDateTime.now());
        }
    }

    /**
     * 为指定推演创建初始回合和阶段
     *
     * @param deductionType 推演ID
     */
    public void initializeDeduction(Long processId, String deductionType) {
        DeductionCacheDTO deduction = deductionCacheService.getDeduction(processId, deductionType);
        if (deduction == null) {
            return;
        }
        // 创建第一个回合
        RoundCacheDTO firstRound = deduction.addNewRound();
        deduction.setCurrentRoundIndex(0);
        firstRound.setStatus(RoundStatus.IN_PROGRESS);
        // 想定开始时间
        firstRound.setStartTime(deduction.getStartTime());
        // 根据推演类型添加不同的阶段
        if (DeductionTypeEnum.ZS.getCode().equals(deductionType)) {
            // 战术推演阶段
            stageRoundService.addStageToRound(firstRound, StageEnum.ZS_COMMAND, 1);
            stageRoundService.addStageToRound(firstRound, StageEnum.ZS_DISPLAY, 2);
        } else if (DeductionTypeEnum.ZY.getCode().equals(deductionType)) {
            // 战役推演阶段
            stageRoundService.addStageToRound(firstRound, StageEnum.ZY_COMMAND, 1);
            stageRoundService.addStageToRound(firstRound, StageEnum.ZY_DISPLAY, 2);
        }

        // 启动第一个阶段
        firstRound.setCurrentStageIndex(0);
        StageCacheDTO firstStage = firstRound.getCurrentStage();
        //默认红方先手
        //  第一个阶段不区分先后手
        if (firstStage != null) {
            firstStage.setStatus(StageStatus.RED_OPERATING);
            firstStage.setCurrentOperator(CampEnum.RED.getCode());
        }
        deductionCacheService.updateDeduction(processId, deductionType, deduction);
    }

    /**
     * 获取推演的先手玩家
     *
     * @return 先手玩家的阵营代码（RED或BLUE）
     */
    private String getFirstPlayer() {
        return RandomUtil.randomInt(1, 100) > 50 ? CampEnum.RED.getCode() : CampEnum.BLUE.getCode();
    }
}
    