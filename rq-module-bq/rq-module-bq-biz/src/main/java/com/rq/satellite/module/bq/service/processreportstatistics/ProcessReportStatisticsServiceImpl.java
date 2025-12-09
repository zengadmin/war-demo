package com.rq.satellite.module.bq.service.processreportstatistics;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.module.bq.controller.admin.command.vo.*;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.ScenarioRespVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.enums.CampEnum;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.service.process.ProcessService;
import com.rq.satellite.module.bq.service.scenario.ScenarioService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processreportstatistics.ProcessReportStatisticsDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.util.object.BeanUtils;

import com.rq.satellite.module.bq.dal.mysql.processreportstatistics.ProcessReportStatisticsMapper;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;

/**
 * 推演进程统计 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
public class ProcessReportStatisticsServiceImpl implements ProcessReportStatisticsService {

    @Resource
    private ProcessReportStatisticsMapper processReportStatisticsMapper;
    @Resource
    private ProcessService processService;
    @Resource
    private ScenarioService scenarioService;


    @Override
    public Long createProcessReportStatistics(ProcessReportStatisticsSaveReqVO createReqVO) {
        // 插入
        ProcessReportStatisticsDO processReportStatistics = BeanUtils.toBean(createReqVO, ProcessReportStatisticsDO.class);
        processReportStatisticsMapper.insert(processReportStatistics);
        // 返回
        return processReportStatistics.getId();
    }

    @Override
    public void updateProcessReportStatistics(ProcessReportStatisticsSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessReportStatisticsExists(updateReqVO.getId());
        // 更新
        ProcessReportStatisticsDO updateObj = BeanUtils.toBean(updateReqVO, ProcessReportStatisticsDO.class);
        processReportStatisticsMapper.updateById(updateObj);
    }

    @Override
    public void deleteProcessReportStatistics(Long id) {
        // 校验存在
        validateProcessReportStatisticsExists(id);
        // 删除
        processReportStatisticsMapper.deleteById(id);
    }

    private void validateProcessReportStatisticsExists(Long id) {
        if (processReportStatisticsMapper.selectById(id) == null) {
            throw exception(PROCESS_REPORT_STATISTICS_NOT_EXISTS);
        }
    }

    @Override
    public ProcessReportStatisticsDO getProcessReportStatistics(Long id) {
        return processReportStatisticsMapper.selectById(id);
    }

    @Override
    public ReportStatisticsDataVO getStatisticsData(Long processId, String mapType) {
        ProcessDO processDO = processService.getProcess(processId);
        int roundNum = processDO.getStep();
        if(mapType.equals( DeductionTypeEnum.ZS.getCode())){
            roundNum = roundNum * 5;
        }
        ReportStatisticsDataVO reportStatisticsDataVO = new ReportStatisticsDataVO();
        reportStatisticsDataVO.setBlueDamaged(processReportStatisticsMapper.getDamagedData(processId,mapType, CampEnum.BLUE.getCode(),roundNum));
        reportStatisticsDataVO.setRedDamaged(processReportStatisticsMapper.getDamagedData(processId,mapType, CampEnum.RED.getCode(),roundNum));
        reportStatisticsDataVO.setBlueDeath(processReportStatisticsMapper.getDeathData(processId,mapType, CampEnum.BLUE.getCode(),roundNum));
        reportStatisticsDataVO.setRedDeath(processReportStatisticsMapper.getDeathData(processId,mapType, CampEnum.RED.getCode(),roundNum));
        reportStatisticsDataVO.setRedIntact(processReportStatisticsMapper.getIntactData(processId,mapType, CampEnum.BLUE.getCode(),roundNum));
        reportStatisticsDataVO.setBlueIntact(processReportStatisticsMapper.getIntactData(processId,mapType, CampEnum.RED.getCode(),roundNum));
        reportStatisticsDataVO.setRoundNum(roundNum);
        // 轻伤1~3 中伤4~6 重伤7~9 死亡
        reportStatisticsDataVO.setRedComprehensive(processReportStatisticsMapper.getComprehensiveData(processId,mapType,CampEnum.RED.getCode()));
        reportStatisticsDataVO.setBlueComprehensive(processReportStatisticsMapper.getComprehensiveData(processId,mapType,CampEnum.BLUE.getCode()));
        return reportStatisticsDataVO;
    }

    @Override
    public PageResult<ProcessReportStatisticsDO> getProcessReportStatisticsPage(ProcessReportStatisticsPageReqVO pageReqVO) {
        return processReportStatisticsMapper.selectPage(pageReqVO);
    }

    @Override
    public void addStatistics(LightWeaponParamVO param, ProcessChessDO target) {
        //武器射击
        ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
        processReportStatistics.setProcessId(param.getProcessId());
        processReportStatistics.setMapType(param.getDeductionType());
        processReportStatistics.setCampCode(param.getCampCode());
        processReportStatistics.setCmdCode(param.getCmdCode());
        processReportStatistics.setProcessChessId(param.getChessId());
        processReportStatistics.setRoundId(param.getRoundId());
        processReportStatistics.setLossLevel(param.getLossLevel());

        processReportStatistics.setTargetProcessChessId(target.getId());
        processReportStatistics.setDeathStatus(target.getDeathStatus());

        processReportStatisticsMapper.insert(processReportStatistics);

    }

    @Override
    public void addStatistics(ArtilleryParamVO param) {
        //炮击
        if(ObjectUtil.isNotEmpty(param.getProcessChessDieList())){
            param.getProcessChessDieList().stream().forEach(target->{
                ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
                processReportStatistics.setProcessId(param.getProcessId());
                processReportStatistics.setMapType(param.getDeductionType());
                processReportStatistics.setCampCode(param.getCampCode());
                processReportStatistics.setCmdCode(param.getCmdCode());
                processReportStatistics.setProcessChessId(param.getChessId());
                processReportStatistics.setRoundId(param.getRoundId());
                processReportStatistics.setLossLevel(0);
                processReportStatistics.setTargetProcessChessId(target.getId());
                processReportStatistics.setDeathStatus(target.getDeathStatus());

                processReportStatisticsMapper.insert(processReportStatistics);
            });
        }
        if(ObjectUtil.isNotEmpty(param.getArtilleryLossList())){
            param.getArtilleryLossList().stream().forEach(target->{
                ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
                processReportStatistics.setProcessId(param.getProcessId());
                processReportStatistics.setMapType(param.getDeductionType());
                processReportStatistics.setCampCode(param.getCampCode());
                processReportStatistics.setCmdCode(param.getCmdCode());
                processReportStatistics.setProcessChessId(param.getChessId());
                processReportStatistics.setRoundId(param.getRoundId());
                processReportStatistics.setLossLevel(target.getLossLevel());
                processReportStatistics.setTargetProcessChessId(target.getChessId());
                processReportStatistics.setDeathStatus(0);
                processReportStatisticsMapper.insert(processReportStatistics);
            });
        }

    }

    @Override
    public void addStatistics(BombingParamVO param) {
        //轰炸
        if(ObjectUtil.isNotEmpty(param.getProcessChessDieList())){
            param.getProcessChessDieList().stream().forEach(target->{
                ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
                processReportStatistics.setProcessId(param.getProcessId());
                processReportStatistics.setMapType(param.getDeductionType());
                processReportStatistics.setCampCode(param.getCampCode());
                processReportStatistics.setCmdCode(param.getCmdCode());
                processReportStatistics.setProcessChessId(param.getChessId());
                processReportStatistics.setRoundId(param.getRoundId());
                processReportStatistics.setLossLevel(0);
                processReportStatistics.setTargetProcessChessId(target.getId());
                processReportStatistics.setDeathStatus(target.getDeathStatus());

                processReportStatisticsMapper.insert(processReportStatistics);
            });
        }
        if(ObjectUtil.isNotEmpty(param.getBombingDTOList())){
            param.getBombingDTOList().stream().forEach(target->{
                ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
                processReportStatistics.setProcessId(param.getProcessId());
                processReportStatistics.setMapType(param.getDeductionType());
                processReportStatistics.setCampCode(param.getCampCode());
                processReportStatistics.setCmdCode(param.getCmdCode());
                processReportStatistics.setProcessChessId(param.getChessId());
                processReportStatistics.setRoundId(param.getRoundId());
                if(null!=target.getLossLevel()){
                    processReportStatistics.setLossLevel(target.getLossLevel().intValue());
                }else {
                    processReportStatistics.setLossLevel(0);
                }
                processReportStatistics.setTargetProcessChessId(target.getChessId());
                processReportStatistics.setDeathStatus(0);
                processReportStatisticsMapper.insert(processReportStatistics);
            });
        }

    }

    @Override
    public void addStatistics(DirectFireParamVO param,ProcessChessDO attacker, ProcessChessDO defenderChess) {
        //直瞄攻击
        //攻防损失等级
        ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
        processReportStatistics.setProcessId(param.getProcessId());
        processReportStatistics.setMapType(param.getDeductionType());
        processReportStatistics.setCampCode(param.getCampCode());
        processReportStatistics.setCmdCode(param.getCmdCode());
        processReportStatistics.setProcessChessId(defenderChess.getId());
        processReportStatistics.setRoundId(param.getRoundId());
        if(null!=param.getAttackerLossLevel()){
            processReportStatistics.setLossLevel(param.getAttackerLossLevel().intValue());
        }else{
            processReportStatistics.setLossLevel(0);
        }

        processReportStatistics.setTargetProcessChessId(attacker.getId());
        processReportStatistics.setDeathStatus(attacker.getDeathStatus());
        processReportStatisticsMapper.insert(processReportStatistics);

        //防守方损失等级
        ProcessReportStatisticsDO processReportStatisticsDefenderChess = new ProcessReportStatisticsDO();
        processReportStatisticsDefenderChess.setProcessId(param.getProcessId());
        processReportStatisticsDefenderChess.setMapType(param.getDeductionType());
        processReportStatisticsDefenderChess.setCampCode(param.getCampCode());
        processReportStatisticsDefenderChess.setCmdCode(param.getCmdCode());
        processReportStatisticsDefenderChess.setProcessChessId(param.getChessId());
        processReportStatisticsDefenderChess.setRoundId(param.getRoundId());
        if(null!=param.getDefenderLossLevel()){
            processReportStatisticsDefenderChess.setLossLevel(param.getDefenderLossLevel().intValue());
        }else{
            processReportStatisticsDefenderChess.setLossLevel(0);
        }
        processReportStatisticsDefenderChess.setTargetProcessChessId(defenderChess.getId());
        processReportStatisticsDefenderChess.setDeathStatus(defenderChess.getDeathStatus());
        processReportStatisticsMapper.insert(processReportStatisticsDefenderChess);
    }

    @Override
    public void addStatistics(IndirectFireParamVO param, ProcessChessDO attacker, ProcessChessDO defenderChess) {
        //间苗
        //攻防损失等级
        ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
        processReportStatistics.setProcessId(param.getProcessId());
        processReportStatistics.setMapType(param.getDeductionType());
        processReportStatistics.setCampCode(param.getCampCode());
        processReportStatistics.setCmdCode(param.getCmdCode());
        processReportStatistics.setProcessChessId(defenderChess.getId());
        processReportStatistics.setRoundId(param.getRoundId());
        if(null!=param.getAttackerLossLevel()){
            processReportStatistics.setLossLevel(param.getAttackerLossLevel().intValue());
        }else{
            processReportStatistics.setLossLevel(0);
        }
        processReportStatistics.setTargetProcessChessId(attacker.getId());
        processReportStatistics.setDeathStatus(attacker.getDeathStatus());
        processReportStatisticsMapper.insert(processReportStatistics);

        //防守方损失等级
        ProcessReportStatisticsDO processReportStatisticsDefenderChess = new ProcessReportStatisticsDO();
        processReportStatisticsDefenderChess.setProcessId(param.getProcessId());
        processReportStatisticsDefenderChess.setMapType(param.getDeductionType());
        processReportStatisticsDefenderChess.setCampCode(param.getCampCode());
        processReportStatisticsDefenderChess.setCmdCode(param.getCmdCode());
        processReportStatisticsDefenderChess.setProcessChessId(param.getChessId());
        processReportStatisticsDefenderChess.setRoundId(param.getRoundId());
        if(null!=param.getDefenderLossLevel()){
            processReportStatisticsDefenderChess.setLossLevel(param.getDefenderLossLevel().intValue());
        }else{
            processReportStatisticsDefenderChess.setLossLevel(0);
        }
        processReportStatisticsDefenderChess.setTargetProcessChessId(defenderChess.getId());
        processReportStatisticsDefenderChess.setDeathStatus(defenderChess.getDeathStatus());
        processReportStatisticsMapper.insert(processReportStatisticsDefenderChess);
    }

    @Override
    public void addStatistics(LongRangeArtilleryParamVO param) {
        //远程炮击
        if(!param.getProcessChessDieList().isEmpty()){
            param.getProcessChessDieList().stream().forEach(target->{
                ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
                processReportStatistics.setProcessId(param.getProcessId());
                processReportStatistics.setMapType(param.getDeductionType());
                processReportStatistics.setCampCode(param.getCampCode());
                processReportStatistics.setCmdCode(param.getCmdCode());
                processReportStatistics.setProcessChessId(param.getChessId());
                processReportStatistics.setRoundId(param.getRoundId());
                processReportStatistics.setLossLevel(0);
                processReportStatistics.setTargetProcessChessId(target.getId());
                processReportStatistics.setDeathStatus(target.getDeathStatus());

                processReportStatisticsMapper.insert(processReportStatistics);
            });
        }
        if(!param.getLongRangeArtilleryDTOList().isEmpty()){
            param.getLongRangeArtilleryDTOList().stream().forEach(target->{
                ProcessReportStatisticsDO processReportStatistics = new ProcessReportStatisticsDO();
                processReportStatistics.setProcessId(param.getProcessId());
                processReportStatistics.setMapType(param.getDeductionType());
                processReportStatistics.setCampCode(param.getCampCode());
                processReportStatistics.setCmdCode(param.getCmdCode());
                processReportStatistics.setProcessChessId(param.getChessId());
                processReportStatistics.setRoundId(param.getRoundId());
                processReportStatistics.setTargetProcessChessId(target.getChessId());
                processReportStatistics.setDeathStatus(0);
                if(null!=target.getLossLevel()){
                    processReportStatistics.setLossLevel(target.getLossLevel().intValue());
                }
                processReportStatisticsMapper.insert(processReportStatistics);
            });
        }
    }

}