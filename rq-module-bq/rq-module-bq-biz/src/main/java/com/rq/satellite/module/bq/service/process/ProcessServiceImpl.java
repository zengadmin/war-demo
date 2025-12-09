package com.rq.satellite.module.bq.service.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessSeatDO;
import com.rq.satellite.module.bq.dal.dataobject.processfsfile.ProcessFsFileDO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioDO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioFsFileDO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioSeatDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessChessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessSeatMapper;
import com.rq.satellite.module.bq.dal.mysql.processfsfile.ProcessFsFileMapper;
import com.rq.satellite.module.bq.dal.mysql.scenario.ScenarioMapper;
import com.rq.satellite.module.bq.dal.mysql.scenariofsfile.ScenarioFsFileMapper;
import com.rq.satellite.module.bq.engine.model.dto.DeduceProcessDTO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.engine.service.DeductionRoundStageService;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.enums.ProcessStateEnum;
import com.rq.satellite.module.bq.service.map.IChessboardMapService;
import com.rq.satellite.module.bq.service.processchesshis.ProcessChessHisService;
import com.rq.satellite.module.bq.service.scenario.ScenarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PROCESS_NOT_EXISTS;

/**
 * 推演进程 Service 实现类
 *
 * @author 睿淇科技
 */
@Service
@Validated
public class ProcessServiceImpl implements ProcessService {

    @Resource
    private ProcessMapper processMapper;
    @Resource
    private ScenarioService scenarioService;
    @Resource
    private ScenarioMapper scenarioMapper;
    @Resource
    private ProcessSeatMapper processSeatMapper;
    @Resource
    private ProcessChessMapper processChessMapper;
    @Resource
    private IChessboardMapService chessboardMapService;
    @Resource
    private DeductionRoundStageService deductionService;
    @Resource
    private ProcessChessHisService processChessHisService;
    @Resource
    private StageRoundService stageRoundService;
    @Resource
    private ProcessFsFileMapper processFsFileMapper;
    @Resource
    private ScenarioFsFileMapper scenarioFsFileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProcess(ProcessSaveReqVO createReqVO) {
        // 1、插入进程
        ProcessDO process = BeanUtils.toBean(createReqVO, ProcessDO.class);
        ScenarioDO scenario = scenarioMapper.selectById(process.getScenarioId());
        process.setProcessState(ProcessStateEnum.NEW.getCode());
        process.setZsMapId(scenario.getZsMapId());
        process.setZyMapId(scenario.getZyMapId());
        process.setStep(scenario.getStep());
        process.setStartTime(scenario.getStartTime());
        process.setZyEquipmentPoint(scenario.getZyEquipmentPoint());
        processMapper.insert(process);
        //2、插入席位
        List<ScenarioSeatDO> scenarioSeatList = scenarioService.getScenarioSeatByScenarioId(process.getScenarioId());
        List<ProcessSeatDO> processSeatList = scenarioSeatList.stream().map(scenarioSeat -> new ProcessSeatDO()
                .setSeatName(scenarioSeat.getSeatName())
                .setScenarioSeatId(scenarioSeat.getId())
                .setProcessId(process.getId())
                .setMapType(scenarioSeat.getMapType())
                .setCountryId(scenarioSeat.getCountryId())
                .setCampCode(scenarioSeat.getCampCode())).collect(Collectors.toList());
        // 默认增加一个zy导调席位
        processSeatList.add(new ProcessSeatDO()
                .setSeatName("席位一")
                .setScenarioSeatId(0L)
                .setProcessId(process.getId())
                .setMapType(DeductionTypeEnum.ZY.getCode())
                .setCampCode("admin"));
        // 默认增加一个zs导调席位
        processSeatList.add(new ProcessSeatDO()
                .setSeatName("席位一")
                .setScenarioSeatId(0L)
                .setProcessId(process.getId())
                .setMapType(DeductionTypeEnum.ZS.getCode())
                .setCampCode("admin"));
        processSeatMapper.insertBatch(processSeatList);

        //3、同步想定已部署的普通棋子和已配置的图外棋子
        // 六角格属性
        Map<String, Map<String, Object>> zsMapDetail = chessboardMapService.getMapDetail(scenario.getZsMapId());
        Map<String, Map<String, Object>> zyMapDetail = chessboardMapService.getMapDetail(scenario.getZyMapId());
        List<ProcessSeatDO> seatList = processSeatMapper.selectListByProcessId(process.getId());
        seatList.forEach(processSeat -> {
            List<ProcessChessDO> processChessList = processChessMapper.selectProcessChessByScenarioIdAndScenarioSeatId(process.getScenarioId(), processSeat.getScenarioSeatId());
            processChessList.forEach(processChess -> {
                processChess.setProcessSeatId(processSeat.getId());
                processChess.setProcessId(process.getId());
                if (DeductionTypeEnum.ZS.getCode().equals(processChess.getMapType())) {
                    processChess.setHexData(zsMapDetail.get(processChess.getHexId()));
                } else if (DeductionTypeEnum.ZY.getCode().equals(processChess.getMapType())) {
                    processChess.setHexData(zyMapDetail.get(processChess.getHexId()));
                }
                processChess.setData(ProcessChessServiceImpl.getChessEntityFromInitData(processChess));
                ChessEntityVO data = processChess.getData();
                if (data != null) {
                    processChess.setChessType(data.getType());
                }
            });
            // 图外棋子
            List<ProcessChessDO> outChessList = processChessMapper.selectProcessOutChessByScenarioIdAndScenarioSeatId(process.getScenarioId(), processSeat.getScenarioSeatId());
            outChessList.forEach(outChess -> {
                outChess.setProcessSeatId(processSeat.getId());
                outChess.setProcessId(process.getId());
                outChess.setData(ProcessChessServiceImpl.getChessEntityFromInitData(outChess));
                ChessEntityVO data = outChess.getData();
                if (data != null) {
                    outChess.setChessType(data.getType());
                }
            });
            processChessList.addAll(outChessList);
            processChessMapper.insertBatch(processChessList);
        });
        // 4、复制fs数据
        List<ScenarioFsFileDO> scenarioFsFileList = scenarioFsFileMapper.selectList(new LambdaQueryWrapperX<ScenarioFsFileDO>()
                .eq(ScenarioFsFileDO::getScenarioId, process.getScenarioId())
                .eq(ScenarioFsFileDO::getDeleted, 0)
        );
        if (null!=scenarioFsFileList&&scenarioFsFileList.size()>0) {
            List<ProcessFsFileDO> list = new ArrayList<>();
            scenarioFsFileList.forEach(scenarioFsFile -> {
                ProcessFsFileDO processFsFileDO = BeanUtils.toBean(scenarioFsFile, ProcessFsFileDO.class);
                processFsFileDO.setProcessId(process.getId());
                processFsFileDO.setId(null);
                list.add(processFsFileDO);
            });
            processFsFileMapper.insertBatch(list);
        }
        //5、初始化推演
        deductionService.createDeduction(new DeduceProcessDTO()
                .setProcessId(process.getId())
                .setStartTime(process.getStartTime())
                .setMaxRound(scenario.getStep()));
        //保存数据
        processChessHisService.saveProcessChessHis(process.getId(), 0, DeductionTypeEnum.ZY.getCode());
        processChessHisService.saveProcessChessHis(process.getId(), 0, DeductionTypeEnum.ZS.getCode());
        // 返回
        return process.getId();
    }

    @Override
    public void updateProcess(ProcessSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessExists(updateReqVO.getId());
        // 更新
        ProcessDO updateObj = BeanUtils.toBean(updateReqVO, ProcessDO.class);
        processMapper.updateById(updateObj);
    }

    @Override
    public void update(ProcessDO processDO) {
        processMapper.updateById(processDO);
    }

    @Override
    public void deleteProcess(Long id) {
        // 校验存在
        validateProcessExists(id);
        // 删除
        processMapper.deleteById(id);
    }

    private void validateProcessExists(Long id) {
        if (processMapper.selectById(id) == null) {
            throw exception(PROCESS_NOT_EXISTS);
        }
    }

    @Override
    public ProcessDO getProcess(Long id) {
        return processMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessDO> getProcessPage(ProcessPageReqVO pageReqVO) {
        return processMapper.selectPage(pageReqVO);
    }

    @Override
    public ProcessRespVO getProcessFsFileId(Long id) {
        ProcessDO processDO = processMapper.selectById(id);
        ProcessRespVO processRespVO = new ProcessRespVO();
        if (ProcessStateEnum.ENDING.isMatch(processDO.getProcessState())) {
            return processRespVO;
        }
        DeductionCacheDTO deduction = stageRoundService.getCurrentDeduction(id, DeductionTypeEnum.ZS.getCode());
        if (deduction == null) {
            return processRespVO;
        }
        Integer facilityLossStartRound = processDO.getFacilityLossStartRound();
        if (facilityLossStartRound == null) {
            return processRespVO;
        }
        int roundNumber = deduction.getCurrentRound().getRoundNumber();

        // 计算小时数
        double hour = (roundNumber - facilityLossStartRound) * 6.0 / 60.0;
        //向上取整
        int hourInt = (int) Math.ceil(hour);
        Long zsFsFileId = processFsFileMapper.selectIdByProcessIdAndMapTypeAndHour(processDO.getId(), DeductionTypeEnum.ZS.getCode(), hourInt * 1.0);
        Long zYFsFileId = processFsFileMapper.selectIdByProcessIdAndMapTypeAndHour(processDO.getId(), DeductionTypeEnum.ZY.getCode(), hourInt * 1.0);
        processRespVO.setZsFsFileId(zsFsFileId)
                .setZyFsFileId(zYFsFileId);
        return processRespVO;
    }


}