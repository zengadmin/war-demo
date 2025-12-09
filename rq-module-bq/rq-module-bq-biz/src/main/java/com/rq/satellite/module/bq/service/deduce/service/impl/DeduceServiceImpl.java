package com.rq.satellite.module.bq.service.deduce.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessMapper;
import com.rq.satellite.module.bq.engine.cache.service.DeduceBaseCache;
import com.rq.satellite.module.bq.engine.cache.service.DeductionCacheService;
import com.rq.satellite.module.bq.engine.command.cmd.service.CmdExecuteService;
import com.rq.satellite.module.bq.engine.enums.RoundStatus;
import com.rq.satellite.module.bq.engine.enums.StageStatus;
import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;
import com.rq.satellite.module.bq.engine.model.dto.StageCacheDTO;
import com.rq.satellite.module.bq.engine.service.DeductionRoundStageService;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.cache.DeduceSearchCacheService;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.StageRoundDTO;
import com.rq.satellite.module.bq.service.deduce.handler.zs.search.ZsSearchService;
import com.rq.satellite.module.bq.service.deduce.handler.zy.search.ZySearchService;
import com.rq.satellite.module.bq.service.deduce.service.DeduceService;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.processchesshis.ProcessChessHisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class DeduceServiceImpl implements DeduceService {
    @Resource
    private DeductionRoundStageService deductionRoundStageService;
    @Resource
    private StageRoundService stageRoundService;
    @Resource
    private CmdExecuteService cmdExecuteService;
    @Resource
    private DeductionCacheService deductionCacheService;
    @Resource
    private PushService pushService;
    @Resource
    private ZsSearchService zsSearchService;
    @Resource
    private ZySearchService zySearchService;

    @Resource
    private ProcessMapper processMapper;
    @Resource
    private List<DeduceBaseCache> deduceBaseCacheList;

    @Resource
    private ProcessChessHisService processChessHisService;

    @Resource
    private ProcessChessService processChessService;

    @Resource
    private DeduceSearchCacheService deduceSearchCacheService;


    @Override
    public void confirmStage(DeduceProcessDTO deduceProcessDTO) {
        Long processId = deduceProcessDTO.getProcessId();
        checkProcess(processId);
        checkStage(deduceProcessDTO);


        DeductionCacheDTO deduction = deductionRoundStageService.confirmStageCompletion(deduceProcessDTO);
        //推送推演回合阶段
        pushStageRound(deduction);

        // 需要zs和zy都确认了才能裁决
        if (deduction.getType().equals(DeductionTypeEnum.ZS)) {
            boolean isZyRound = (deduction.getCurrentRoundIndex() + 1) % 5 == 0;


            boolean zsAllConfirm = deductionRoundStageService.executeZsStage(deduction);
            if (!zsAllConfirm) {
                //zs未全确认
                log.info("zs未全确认");
                return;
            } else {
                //全确认，需要判断是否需要等待zy
                if (!isZyRound) {
                    //如果不是zy回合，则直接裁决zs
                    handleZsDeduction(processId);
                    return;
                } else {
                    // zy的回合，zs全确认，需要判断zy是否全确认
                    DeductionCacheDTO zyDeduction = deductionCacheService.getDeduction(deduction.getProcessId(), DeductionTypeEnum.ZY.getCode());
                    boolean zyAllConfirmed = zyDeduction.getCurrentRound().getCurrentStage().canComplete();
                    if (zyAllConfirmed) {
                        //zy全确认，则裁决
                        handleZsDeduction(processId);
                        handleZyDeduction(deduction.getProcessId());
                        return;
                    }
                }
            }
        } else {
            //zy,得先判断zs是否全确认
            DeductionCacheDTO zsDeduction = stageRoundService.getCurrentDeduction(deduction.getProcessId(), DeductionTypeEnum.ZS.getCode());
            boolean isZyRound = (zsDeduction.getCurrentRoundIndex() + 1) % 5 == 0;
            if (!isZyRound) {
                // 不是zy回合
                log.info("不是zy回合,isZyRound:{}", isZyRound);
                return;
            }
            //只要指令执行阶段
            StageCacheDTO stageCacheDTO = zsDeduction.getCurrentRound().getStages().get(0);
            boolean zsAllConfirmed = stageCacheDTO.isBlueConfirmed() && stageCacheDTO.isRedConfirmed();
            if (!zsAllConfirmed) {
                //zs未全确认
                log.info("zs未全确认,isZyRound:{}", isZyRound);
                return;
            } else {
                // zs全确认，需要判断zy是否全确认
                DeductionCacheDTO zyDeduction = deductionCacheService.getDeduction(deduction.getProcessId(), DeductionTypeEnum.ZY.getCode());
                boolean zyAllConfirmed = zyDeduction.getCurrentRound().getCurrentStage().canComplete();
                if (zyAllConfirmed) {
                    //zy全确认，则裁决
                    handleZsDeduction(processId);
                    handleZyDeduction(deduction.getProcessId());
                }
            }
        }

        checkProcessIsEnd(deduction.getProcessId());

    }

    private void checkStage(DeduceProcessDTO deduceProcessDTO) {
        DeductionCacheDTO zsDeduction = stageRoundService.getCurrentDeduction(deduceProcessDTO.getProcessId(), DeductionTypeEnum.ZS.getCode());
        boolean isZyRound = (zsDeduction.getCurrentRoundIndex() + 1) % 5 == 0;


        String deductionType = deduceProcessDTO.getDeductionType();


        // zy的回合，zs全确认，需要判断zy是否全确认
        DeductionCacheDTO zyDeduction = deductionCacheService.getDeduction(deduceProcessDTO.getProcessId(), DeductionTypeEnum.ZY.getCode());
        boolean zyAllConfirmed = zyDeduction.getCurrentRound().getCurrentStage().canComplete();


        StageCacheDTO stageCacheDTO = zsDeduction.getCurrentRound().getStages().get(0);

        boolean zsAllConfirmed = stageCacheDTO.isBlueConfirmed() && stageCacheDTO.isRedConfirmed();


        if (DeductionTypeEnum.ZS.getCode().equals(deductionType)) {
            if (isZyRound && zsAllConfirmed && !zyAllConfirmed) {
                // 如果是zs回合，zs全确认，但zy未全确认，则认为需要等待zy
                throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR, "请等待战役确认");
            }
        } else {
            if (isZyRound && zyAllConfirmed && !zsAllConfirmed) {
                // 如果是zy回合，zs未全确认，但zy全确认，则认为需要等待zs
                throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR, "请等待战术确认");
            }
        }

    }

    private ProcessDO checkProcess(Long processId) {
        ProcessDO processDO = processMapper.selectById(processId);
        if (processDO == null) {

            throw ServiceExceptionUtil.exception(ErrorCodeConstants.PROCESS_NOT_EXISTS);
        }
        if (ProcessStateEnum.ENDING.isMatch(processDO.getProcessState())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.PROCESS_ALREADY_END);
        }
        return processDO;
    }

    private void handleZsDeduction(Long processId) {
        handleZsDeduction(processId, true);
    }

    private void handleZsDeduction(Long processId, boolean needSearch) {
        DeductionCacheDTO deduction = stageRoundService.getCurrentDeduction(processId, DeductionTypeEnum.ZS.getCode());
        RoundCacheDTO currentRound = deduction.getCurrentRound();
        // 获取先后手
        String currentOperator = currentRound.getCurrentStage().getCurrentOperator();
        // 推送回合阶段显示
        // 清理上回合的被压制状态的棋子。被压制状态的只持续一回合
        processChessService.clearSpecialStatus(deduction.getProcessId(), DeductionTypeEnum.ZS.getCode());
//        // 清理无人机监测的fs数据
//        deduceSearchCacheService.clearUavSearchFsData(deduction.getProcessId());
        // 执行战术推演命令裁决  取出先手方
        cmdExecuteService.execute(deduction.getProcessId(), deduction.getDeductionType(), currentRound.getRoundId(), currentOperator);
        // 执行侦察
        if (needSearch) {
            zsSearchService.search(deduction);
        }
        // 标记当前回合为已完成
        currentRound.setStatus(RoundStatus.COMPLETED);
        currentRound.setEndTime(currentRound.getStartTime().plusMinutes(5));
        stageRoundService.updateCurrentRound(processId, deduction.getDeductionType(), currentRound);

        //保存棋子历史数据
        processChessHisService.saveProcessChessHis(deduction.getProcessId(), Integer.parseInt(deduction.getCurrentRound().getRoundId()), deduction.getDeductionType());
        //  推进到下一回合
        if (!deduction.isOverMaxRound()) {
            deductionRoundStageService.startNextRound(deduction);
        }
        //推送推演回合阶段
        deduction = stageRoundService.getCurrentDeduction(deduction.getProcessId(), deduction.getDeductionType());
        //推送推演回合阶段
        pushStageRound(deduction);
    }

    private void handleZyDeduction(Long processId) {
        // 获取关联的战役推演
        DeductionCacheDTO zyDeduction = deductionCacheService.getDeduction(processId, DeductionTypeEnum.ZY.getCode());
        //  战役红方双方是否阶段确认，这里假定双方都已经确认
        StageCacheDTO currentStage = zyDeduction.getCurrentRound().getCurrentStage();
        currentStage.setRedConfirmed(true);
        currentStage.setBlueConfirmed(true);
        currentStage.setStatus(StageStatus.COMPLETED);
        if (currentStage.canComplete()) {
            RoundCacheDTO zyCurrentRound = zyDeduction.getCurrentRound();
            zyCurrentRound.setEndTime(zyCurrentRound.getStartTime().plusMinutes(5));
            // 推进到下一阶段 即裁决显示阶段
            StageCacheDTO zyNextStage = zyCurrentRound.nextStage();
            zyNextStage.setStatus(StageStatus.RED_OPERATING);
            zyNextStage.setCurrentOperator(getFirstPlayer());
            //zyNextStage.setStartTime(LocalDateTime.now());
            deductionCacheService.updateDeduction(zyDeduction.getProcessId(), zyDeduction.getDeductionType(), zyDeduction);
            //推送推演回合阶段
//            pushStageRound(zyDeduction);
            // 清理上回合的被压制状态的棋子。被压制状态的只持续一回合
            processChessService.clearSpecialStatus(zyDeduction.getProcessId(), DeductionTypeEnum.ZY.getCode());
//            // 清理无人机监测的fs数据
//            deduceSearchCacheService.clearUavSearchFsData(zyDeduction.getProcessId());
            //  1, 获取战役推演当前回合，当前阶段的命令进行裁决
            cmdExecuteService.execute(zyDeduction.getProcessId(), zyDeduction.getDeductionType(), zyCurrentRound.getRoundId(), zyNextStage.getCurrentOperator());
            zySearchService.search(zyDeduction);
            if (!zyDeduction.isOverMaxRound()) {
                // 2,创建并推进到下一回合
                RoundCacheDTO newRound = zyDeduction.addNewRound();
                // 3,初始化新回合的阶段
                stageRoundService.initializeZyRoundStages(newRound);
                zyDeduction.nextRound();
                // 4,启动新回合的第一个阶段
                deductionRoundStageService.startFirstStage(newRound);
                // 5, 更新战役推演缓存
                deductionCacheService.updateDeduction(zyDeduction.getProcessId(), zyDeduction.getDeductionType(), zyDeduction);
            }
            //推送推演回合阶段
            pushStageRound(zyDeduction);
        }
    }

    public void gmConfirmStage(DeduceProcessDTO deduceProcessDTO, boolean needSearch) {
        Long processId = deduceProcessDTO.getProcessId();
        checkProcess(processId);
        DeductionCacheDTO deduction = deductionRoundStageService.confirmStageCompletion(deduceProcessDTO);
        //推送推演回合阶段
//        pushStageRound(deduction);
        //战术推演执行此逻辑
        if (deduction.getType().equals(DeductionTypeEnum.ZS)) {
            Boolean zsAllConfirm = deductionRoundStageService.executeZsStage(deduction);
            if (zsAllConfirm) {
                handleZsDeduction(processId, needSearch);
                // 检查是否是战术推演，且刚好完成了5个回合
                if (DeductionTypeEnum.ZS.equals(deduction.getType()) && (deduction.getCurrentRoundIndex() + 1) % 5 == 0) {
                    log.info("进入zy回合结算，当前回合数：{}", deduction.getCurrentRoundIndex());
                    handleZyDeduction(deduction.getProcessId());
                }
            }
        }
        checkProcessIsEnd(processId);
    }

    private void checkProcessIsEnd(Long processId) {
        DeductionCacheDTO zsDeduction = stageRoundService.getCurrentDeduction(processId, DeductionTypeEnum.ZS.getCode());
        if (zsDeduction.isOverMaxRound()) {
            log.info("{}最大回合数完毕，结束推演", zsDeduction.getProcessId());
            // 最大回合数完毕，结束推演
            processMapper.endProcess(processId, ProcessEndWayEnum.AUTO);
            pushEnd(zsDeduction.getProcessId());
            // 清理redis
            clearCache(processId);
        }
    }

    @Override
    public void gmSwitchRound(DeduceProcessDTO deduceProcessDTO) {
        checkProcess(deduceProcessDTO.getProcessId());
        String deductionType = deduceProcessDTO.getDeductionType();
        if (DeductionTypeEnum.ZS.getCode().equals(deductionType)) {
            DeductionCacheDTO deduction = stageRoundService.getCurrentDeduction(deduceProcessDTO.getProcessId(), DeductionTypeEnum.ZS.getCode());
            if (deduction.isOverMaxRound()) {
                throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR, "已超过最大回合数");
            }
            gmSwitchZsRound(deduceProcessDTO, true);
        } else {
            // 如果是zy，需要多次执行到zy回合结束
            DeductionCacheDTO deduction = stageRoundService.getCurrentDeduction(deduceProcessDTO.getProcessId(), DeductionTypeEnum.ZS.getCode());
            if (deduction.isOverMaxRound()) {
                throw ServiceExceptionUtil.exception(ErrorCodeConstants.COMMON_ERROR, "已超过最大回合数");
            }
            int currentRoundIndex = deduction.getCurrentRoundIndex();
            int count = 5 - currentRoundIndex % 5;
            log.info("开始执行第{}个回合,还需执行{}回合到zy回合结算", currentRoundIndex + 1, count);
            for (int i = 0; i < count; i++) {
                long start = System.currentTimeMillis();
                gmSwitchZsRound(deduceProcessDTO, i == count - 1);
                log.info("第{}个回合结束,耗时{}ms", currentRoundIndex + i, System.currentTimeMillis() - start);
            }
        }

    }

    private void gmSwitchZsRound(DeduceProcessDTO deduceProcessDTO, boolean needSearch) {
        checkProcess(deduceProcessDTO.getProcessId());
        // 强制双方确认
        deduceProcessDTO.setDeductionType(DeductionTypeEnum.ZS.getCode()).setCampType(CampEnum.RED.getCode());
        deductionRoundStageService.confirmStageCompletion(deduceProcessDTO);
        deduceProcessDTO.setCampType(CampEnum.BLUE.getCode());
        gmConfirmStage(deduceProcessDTO, needSearch);
    }

    @Override
    public void gmForceEnd(Long processId) {
        checkProcess(processId);
        DeduceProcessDTO deduceProcessDTO = new DeduceProcessDTO().setProcessId(processId);
        deduceProcessDTO.setDeductionType(DeductionTypeEnum.ZS.getCode()).setCampType(CampEnum.RED.getCode());
        deductionRoundStageService.confirmStageCompletion(deduceProcessDTO);
        deduceProcessDTO.setCampType(CampEnum.BLUE.getCode());
        DeductionCacheDTO deduction = deductionRoundStageService.confirmStageCompletion(deduceProcessDTO);
        //推送推演回合阶段
//        pushStageRound(deduction);
        //战术推演执行此逻辑
        if (deduction.getType().equals(DeductionTypeEnum.ZS)) {
            Boolean allConfirm = deductionRoundStageService.executeZsStage(deduction);
            if (allConfirm) {
                deduction = stageRoundService.getCurrentDeduction(deduction.getProcessId(), deduction.getDeductionType());
                RoundCacheDTO currentRound = deduction.getCurrentRound();
                // 获取先后手
                String currentOperator = currentRound.getCurrentStage().getCurrentOperator();
                // 推送回合阶段显示
//                pushStageRound(deduction);
                // 执行战术推演命令裁决  取出先手方
                cmdExecuteService.execute(deduction.getProcessId(), deduction.getDeductionType(), currentRound.getRoundId(), currentOperator);
                // 执行侦察
                zsSearchService.search(deduction);
                // 标记当前回合为已完成
                currentRound.setStatus(RoundStatus.COMPLETED);
                currentRound.setEndTime(currentRound.getStartTime().plusMinutes(5));
                stageRoundService.updateCurrentRound(deduceProcessDTO.getProcessId(), deduction.getDeductionType(), currentRound);
                // 强制结束zy推演
                handleZyDeduction(deduction.getProcessId());
            }
        }
    }

    @Override
    public void pushEnd(Long processId) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(processId);
        pushDTO.setPushCode(WebsocketCodeEnum.END_DEDUCTION.getCode());
        pushDTO.setCampCodeList(Arrays.asList(CampEnum.RED.getCode(), CampEnum.BLUE.getCode(), CampEnum.ADMIN.getCode()));
        pushDTO.setMapType(DeductionTypeEnum.ZS.getCode());
        DeductionCacheDTO zsDeduction = stageRoundService.getCurrentDeduction(processId, DeductionTypeEnum.ZS.getCode());
        DeductionCacheDTO zyDeduction = stageRoundService.getCurrentDeduction(processId, DeductionTypeEnum.ZY.getCode());
        StageRoundDTO stageRoundDTO = new StageRoundDTO();
        stageRoundDTO.setZsDeduction(zsDeduction);
        stageRoundDTO.setZyDeduction(zyDeduction);
        pushDTO.setPushData(stageRoundDTO);
        pushService.pushData(pushDTO);
        pushDTO.setMapType(DeductionTypeEnum.ZY.getCode());
        pushService.pushData(pushDTO);
    }

    @Override
    public void clearCache(Long processId) {
        for (DeduceBaseCache deduceBaseCache : deduceBaseCacheList) {
            deduceBaseCache.clearDeduceData(processId);
        }
    }

    private String getFirstPlayer() {
        return RandomUtil.randomInt(1, 100) > 50 ? CampEnum.RED.getCode() : CampEnum.BLUE.getCode();
    }

    /**
     * 推送推演回合阶段
     *
     * @param deduction
     */
    private void pushStageRound(DeductionCacheDTO deduction) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(deduction.getProcessId());
        pushDTO.setMapType(DeductionTypeEnum.ZS.getCode());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(CampEnum.RED.getCode());
        campCodeList.add(CampEnum.BLUE.getCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        DeductionCacheDTO zsDeduction = stageRoundService.getCurrentDeduction(deduction.getProcessId(), DeductionTypeEnum.ZS.getCode());
        DeductionCacheDTO zyDeduction = stageRoundService.getCurrentDeduction(deduction.getProcessId(), DeductionTypeEnum.ZY.getCode());
        StageRoundDTO stageRoundDTO = new StageRoundDTO();
        stageRoundDTO.setZsDeduction(zsDeduction);
        stageRoundDTO.setZyDeduction(zyDeduction);
        pushDTO.setPushData(stageRoundDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.STAGE_ROUND.getCode());
        pushService.pushData(pushDTO);
        pushDTO.setMapType(DeductionTypeEnum.ZY.getCode());
        pushService.pushData(pushDTO);
    }


    @Override
    public RoundCacheDTO getCurrentRound(Long processId, String deductionType) {
        RoundCacheDTO currentRound = stageRoundService.getCurrentRound(processId, deductionType);
        if (currentRound == null) {
            ProcessDO processDO = processMapper.selectById(processId);
            if (ProcessStateEnum.ENDING.isMatch(processDO.getProcessState())) {
                Integer roundId;
                Integer zyMaxRound = processDO.getStep();
                int duration;
                if (DeductionTypeEnum.ZS.getCode().equals(deductionType)) {
                    roundId = zyMaxRound * 5;
                    duration = 6;
                } else {
                    roundId = zyMaxRound;
                    duration = 30;
                }
                currentRound = new RoundCacheDTO(roundId.toString(), deductionType, roundId, duration);
            }
        }

        return currentRound;
    }
}
