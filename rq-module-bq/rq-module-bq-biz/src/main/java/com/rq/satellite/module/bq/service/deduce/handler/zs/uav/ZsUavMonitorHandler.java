package com.rq.satellite.module.bq.service.deduce.handler.zs.uav;

import cn.hutool.core.collection.CollUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.command.vo.UavMonitorParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessMapper;
import com.rq.satellite.module.bq.dal.mysql.processfsfile.ProcessFsFileMapper;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.engine.model.dto.RoundCacheDTO;
import com.rq.satellite.module.bq.engine.service.StageRoundService;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.cache.DeduceSearchCacheService;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.UavMonitorEffectDTO;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_UAV_MONITOR)
public class ZsUavMonitorHandler extends AbstractBusinessHandler<UavMonitorParamVO> {
    @Resource
    private DeduceSearchCacheService deduceSearchCacheService;

    @Resource
    private ProcessFsFileMapper processFsFileMapper;

    @Resource
    private StageRoundService stageRoundService;

    @Resource
    private ProcessMapper processMapper;

    @Override
    public void executeCommand(UavMonitorParamVO param) {
        ProcessDO processDO = processMapper.selectById(param.getProcessId());

        Integer facilityLossStartRound = processDO.getFacilityLossStartRound();
        if (facilityLossStartRound == null) {
            return;
        }

        RoundCacheDTO zs = stageRoundService.getCurrentRound(param.getProcessId(), DeductionTypeEnum.ZS.getCode());
        int roundNumber = zs.getRoundNumber();

        // 计算小时数
        double hour = (roundNumber - facilityLossStartRound) * 6.0 / 60.0;
        //向上取整
        int hourInt = (int) Math.ceil(hour);

        Map<String, Double> fsData = processFsFileMapper
                .selectDataByProcessIdAndMapTypeAndHour(processDO.getId(),
                        param.getDeductionType(), hourInt * 1.0);

        if (fsData == null) {
            //没有fs数据
            return;
        }
        List<String> hexIdList = param.getPath();
        Map<String, Double> monitorData = new HashMap<>();
        for (String hexId : hexIdList) {
            Double value = fsData.get(hexId);
            if (value != null) {
                monitorData.put(hexId, value);
            }
        }
        param.setMonitorData(monitorData);
        if (CollUtil.isNotEmpty(monitorData)) {
            Map<String, Double> uavSearchFsData = deduceSearchCacheService.getUavSearchFsData(param.getProcessId(), param.getDeductionType(), param.getCampCode());
            if (uavSearchFsData == null) {
                uavSearchFsData = new HashMap<>();
            }
            uavSearchFsData.putAll(monitorData);
            deduceSearchCacheService.addUavSearchFsData(param.getProcessId(), param.getDeductionType(), param.getCampCode(), uavSearchFsData);
        }
    }

    @Override
    public void commandResult(UavMonitorParamVO param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        Map<String, Double> monitorData = param.getMonitorData();
        if (CollUtil.isEmpty(monitorData)) {
            super.addReport(param, processChess, String.format("%s没有监测到数据", processChess.getChessName()));
        } else {
            StringBuilder sb = new StringBuilder();
            monitorData.forEach((hexId, value) -> sb.append(hexId).append(":").append(value).append("，"));
            String collect = sb.deleteCharAt(sb.length() - 1).toString();
            super.addReport(param, processChess, String.format("%s监测到数据：%s", processChess.getChessName(), collect));

            // 推送数据
            pushMoveEffect(param);
        }

    }

    private void pushMoveEffect(UavMonitorParamVO param) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(param.getCampCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        UavMonitorEffectDTO effectDTO = new UavMonitorEffectDTO();
        effectDTO.setAttackType(param.getCmdCode());
        effectDTO.setMonitorData(param.getMonitorData());
        pushDTO.setPushData(effectDTO);
        pushDTO.setPushCode(WebsocketCodeEnum.UAV_MONITOR.getCode());
        pushService.pushData(pushDTO);
    }

    @Override
    protected CommonResult cmdValidate(UavMonitorParamVO param) {
        List<String> hexIdList = param.getPath();
        if (hexIdList == null || hexIdList.isEmpty()) {
            return CommonResult.error(8, "请选择要侦察的六角格");
        }
        if (hexIdList.size() > 20) {
            return CommonResult.error(8, "最多只能选择20个六角格");
        }
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        String startHexId = processChess.getHexId();

        // hexIdList的六角格必须相邻
        for (String hexId : hexIdList) {
            if (HexagonUtil.distanceBetweenHexNums(startHexId, hexId) != 1) {
                return CommonResult.error(8, "所选六角格必须相邻");
            }
            startHexId = hexId;
        }


        String chessType = processChess.getChessType();
        if (!ChessSmallTypeEnums.ZY.getCode().equals(chessType)) {
            return CommonResult.error(8, "该棋子类型无法执行此指令");
        }

        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(UavMonitorParamVO param) {
        super.addCommand(param);
        return CommonResult.success();
    }

}
