package com.rq.satellite.module.bq.service.process;

import com.rq.satellite.module.bq.controller.admin.process.vo.fs.FsSearchInfoVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.dal.dataobject.processfsfile.ProcessFsFileDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessChessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessMapper;
import com.rq.satellite.module.bq.dal.mysql.processfsfile.ProcessFsFileMapper;
import com.rq.satellite.module.bq.engine.cache.service.DeductionCacheService;
import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.service.DeductionRoundStageService;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.cache.DeduceSearchCacheService;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.service.DeduceService;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;


/**
 * 推演进程棋子 Service 实现类
 *
 *
 */
@Service
@Validated
@Slf4j
public class DeductionServiceImpl implements DeductionService {
    @Resource
    private PushService pushService;
    @Resource
    private DeductionRoundStageService deductionService;
    @Resource
    private DeductionCacheService deductionCacheService;
    @Resource
    private ProcessMapper processMapper;
    @Resource
    private ProcessChessMapper processChessMapper;
    @Resource
    private DeduceSearchCacheService deduceSearchCacheService;
    @Resource
    private DeduceService deduceService;
    @Resource
    private ProcessFsFileMapper processFsFileMapper;

    @Override
    public void start(Long processId) {
        DeductionCacheDTO zsDeduction = deductionCacheService.getDeduction(processId, DeductionTypeEnum.ZS.getCode());
        if (zsDeduction != null) {
            int currentRoundIndex = zsDeduction.getCurrentRoundIndex();
            if (currentRoundIndex >= 0) {
                throw exception(ErrorCodeConstants.PROCESS_ALREADY_STARTED);
            }
        }
        DeductionCacheDTO zyDeduction = deductionCacheService.getDeduction(processId, DeductionTypeEnum.ZY.getCode());
        if (zyDeduction != null) {
            int currentRoundIndex = zyDeduction.getCurrentRoundIndex();
            if (currentRoundIndex >= 0) {
                throw exception(ErrorCodeConstants.PROCESS_ALREADY_STARTED);
            }
        }

        deductionService.startDeduction(new DeduceProcessDTO()
                .setProcessId(processId));
        ProcessDO processDO = new ProcessDO();
        processDO.setId(processId);
        processDO.setProcessState(ProcessStateEnum.RUNNING.getCode());
        processMapper.updateById(processDO);
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(processId);
        pushDTO.setMapType(DeductionTypeEnum.ZS.getCode());
        pushDTO.setPushCode(WebsocketCodeEnum.START_DEDUCTION.getCode());
        pushDTO.setPushData(deductionCacheService.getDeduction(processId, DeductionTypeEnum.ZS.getCode()));
        pushDTO.setCampCodeList(Arrays.asList(CampEnum.RED.getCode(), CampEnum.BLUE.getCode(), CampEnum.ADMIN.getCode()));
        pushService.pushData(pushDTO);
        pushDTO.setMapType(DeductionTypeEnum.ZY.getCode());
        pushDTO.setPushData(deductionCacheService.getDeduction(processId, DeductionTypeEnum.ZY.getCode()));
        pushService.pushData(pushDTO);
    }



    @Override
    public List<ProcessChessDO> getSearchChess(Long processId, String deductionType, String campCode) {
        List<Long> list = deduceSearchCacheService.getSearchChess(processId, deductionType, campCode);
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return processChessMapper.selectByIds(list);
    }

    @Override
    public void endProcess(Long processId) {
        ProcessDO processDO = processMapper.selectById(processId);
        if (processDO == null) {
            throw exception(ErrorCodeConstants.PROCESS_NOT_EXISTS);
        }
        Integer processState = processDO.getProcessState();
        if (ProcessStateEnum.ENDING.isMatch(processState)) {
            throw exception(ErrorCodeConstants.PROCESS_ALREADY_END);
        }

        processDO.setProcessState(ProcessStateEnum.ENDING.getCode());
        deduceService.gmForceEnd(processId);
        int ended = processMapper.endProcess(processDO.getId(),ProcessEndWayEnum.HAND);
        if (ended <= 0) {
            throw exception(ErrorCodeConstants.OPERATION_ERROR);
        }
        deduceService.pushEnd(processId);
        deduceService.clearCache(processId);
    }

    @Override
    public FsSearchInfoVO getSearchFs(Long processId, String mapType, String campCode) {
        Map<String, Double> fsData = deduceSearchCacheService.getUavSearchFsData(processId, mapType, campCode);
        if (fsData == null) {
            return new FsSearchInfoVO();
        }
        FsSearchInfoVO infoVO = new FsSearchInfoVO().setFsData(fsData);

        ProcessDO processDO = processMapper.selectById(processId);
        Integer facilityLossStartRound = processDO.getFacilityLossStartRound();
        DeductionCacheDTO zsDeduction = deductionCacheService.getDeduction(processId, DeductionTypeEnum.ZS.getCode());
        if (zsDeduction !=null && facilityLossStartRound != null){
            int roundNumber = zsDeduction.getCurrentRound().getRoundNumber();
            // 计算小时数
            double hour = (roundNumber - facilityLossStartRound) * 6.0 / 60.0;
            //向上取整
            int hourInt = (int) Math.ceil(hour);
            ProcessFsFileDO fileDO = processFsFileMapper.selectByProcessIdAndMapTypeAndHour(processDO.getId(), mapType, hourInt * 1.0);
            if (fileDO == null) {
                return infoVO;
            }
        }

        return infoVO;
    }

}