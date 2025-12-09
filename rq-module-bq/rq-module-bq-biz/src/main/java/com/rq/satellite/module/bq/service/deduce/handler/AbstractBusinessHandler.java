package com.rq.satellite.module.bq.service.deduce.handler;


import cn.hutool.json.JSONUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.processreport.vo.ProcessReportSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.cache.service.DeduceCommandCacheService;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.engine.command.handler.AbstractCmdHandler;
import com.rq.satellite.module.bq.enums.*;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.MoveEffectDTO;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.processreport.ProcessReportService;
import com.rq.satellite.module.bq.service.processreportstatistics.ProcessReportStatisticsService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
public abstract class AbstractBusinessHandler<T extends BaseCmdParam> extends AbstractCmdHandler<T> {
    @Resource
    protected DeduceCommandCacheService deduceCommandCacheService;
    @Resource
    public ProcessChessService processChessService;
    @Resource
    public PushService pushService;
    @Resource
    private ProcessReportService processReportService;
    @Resource
    public ProcessReportStatisticsService processReportStatisticsService;

    @Override
    protected final CommonResult<Boolean> doHandle(T param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        if (processChess == null) {
            log.error("棋子不存在, processId: {}, chessId: {}", param.getProcessId(), param.getChessId());
            return CommonResult.error(1, "棋子不存在");
        }
        if (processChess.getDeathStatus().equals(DeathStatusEnum.DEATH.getCode())) {
            log.error("棋子已死亡, processId: {}, chessId: {}", param.getProcessId(), param.getChessId());
            return CommonResult.error(2, "棋子已死亡");
        }
        BaseCmdParam command = deduceCommandCacheService.getCommand(param.getProcessId(), param.getTaskId());
        if (command == null) {
            log.error("命令不存在, processId: {}, taskId: {}", param.getProcessId(), param.getTaskId());
            return CommonResult.error(3, "命令不存在");
        }
        // 任务裁决处理
        executeCommand(param);
        // 裁决结果处理
        handleCommandResult(param);
        return CommonResult.success(Boolean.TRUE);
    }

    public abstract void executeCommand(T param);

    public abstract void commandResult(T param);

    public void handleCommandResult(T param) {
        // 裁决结果处理
        commandResult(param);
        // 删除命令
        deleteCommand(param);
    }

    /**
     * 获取任务列表
     *
     * @param param
     * @return
     */
    public List<BaseCmdParam> getCommandList(T param) {
        return deduceCommandCacheService.getCommandList(param.getProcessId(), param.getDeductionType(), param.getRoundId());
    }

    public void deleteCommand(T param) {
        deduceCommandCacheService.removeCommand(param.getProcessId(), param.getTaskId());
    }

    public void addCommand(T param) {
        // 添加命令到缓存
        deduceCommandCacheService.addCommand(param);
    }

    public void updateCommand(BaseCmdParam param) {
        // 更新命令到缓存
        deduceCommandCacheService.updateCommand(param);
    }

    /**
     * 获取六角格的敌方棋子
     *
     * @param param
     * @param processChess
     * @param hexagonNum
     * @return
     */
    public List<ProcessChessDO> getEnemyChess(BaseCmdParam param, ProcessChessDO processChess, String hexagonNum) {
        ProcessChessSaveReqVO processChessSaveReqVO = new ProcessChessSaveReqVO();
        processChessSaveReqVO.setProcessId(param.getProcessId());
        //敌方阵营code
        processChessSaveReqVO.setCampCode(CampEnum.BLUE.getCode().equals(processChess.getCampCode()) ? CampEnum.RED.getCode() : CampEnum.BLUE.getCode());
        processChessSaveReqVO.setHexId(hexagonNum);
        processChessSaveReqVO.setMapType(param.getDeductionType());
        processChessSaveReqVO.setDeathStatus(DeathStatusEnum.ALIVE.getCode());
        return processChessService.getProcessChessList(processChessSaveReqVO);
    }

    /**
     * 判断两个六角格之间是否通视
     *
     * @param hexNumA
     * @param hexNumB
     * @param param
     * @return
     */
    public static Boolean lineOfSight(String hexNumA, String hexNumB, BaseCmdParam param) {
        List<Hexagon> hexagons = HexagonUtil.hexagonBetweenHexNums(hexNumA, hexNumB);
        for (Hexagon hexagon : hexagons) {
            Hexagon hexagonByMap = HexagonUtil.getHexagonByMap(hexagon.getId(), param.getMapId());
            // 如果地图中找不到该六边形，默认视为可通行（或根据业务决定）
            if (hexagonByMap == null) {
                continue; // 或者 return false; 视需求而定
            }
            String terrainCode = hexagonByMap.getTerrainCode();
            // 检查是否为阻挡视线的地形
            if (param.getDeductionType().equals(DeductionTypeEnum.ZS.getCode())) {
                if (TerrainEnum.ZS_JZBY.getCode().equals(terrainCode)
                        || TerrainEnum.ZS_PTSN.getCode().equals(terrainCode)
                        || TerrainEnum.ZS_JGSN.getCode().equals(terrainCode)
                        || TerrainEnum.ZS_FWRK.getCode().equals(terrainCode)
                        || TerrainEnum.ZS_PTSN_SCSS.getCode().equals(terrainCode)
                        || TerrainEnum.ZS_PTSN_CCSS.getCode().equals(terrainCode)
                        || TerrainEnum.ZS_JZBY_SCSS.getCode().equals(terrainCode)
                        || TerrainEnum.ZS_JZBY_CCSS.getCode().equals(terrainCode)
                ) {
                    return false; // 视线被阻挡
                }
            }
        }
        return true; // 无障碍，视线通畅
    }

    public void handlerChessDie(BaseCmdParam param, ProcessChessDO processChess) {
        // 1 删除棋子命令
        deduceCommandCacheService.removeCommand(param.getProcessId(), param.getTaskId());
        // 2 推送棋子页面删除
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(CampEnum.RED.getCode());
        campCodeList.add(CampEnum.BLUE.getCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        pushDTO.setPushData(processChess);
        pushDTO.setPushCode(WebsocketCodeEnum.CHESS_DEATH.getCode());
        pushService.pushData(pushDTO);
    }

    public void addReport(BaseCmdParam param, ProcessChessDO processChess, String reportResult) {
        ProcessReportSaveReqVO processReportSaveReqVO = new ProcessReportSaveReqVO();
        processReportSaveReqVO.setProcessId(param.getProcessId());
        processReportSaveReqVO.setMapType(param.getDeductionType());
        processReportSaveReqVO.setCampCode(processChess.getCampCode());
        processReportSaveReqVO.setRoundId(param.getRoundId());
        processReportSaveReqVO.setCmdCode(param.getCmdCode());
        processReportSaveReqVO.setReportResult(reportResult);
        processReportSaveReqVO.setChessId(processChess.getId());
        processReportSaveReqVO.setChessName(processChess.getChessName());
        processReportSaveReqVO.setAttachmentUrl(processChess.getAttachment());
        processReportSaveReqVO.setData(JSONUtil.toJsonStr(param));
        processReportService.createProcessReport(processReportSaveReqVO);
        // 推送战报
        this.pushReport(param, processReportSaveReqVO);

    }

    public void pushReport(BaseCmdParam param, ProcessReportSaveReqVO processReportSaveReqVO) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(param.getProcessId());
        pushDTO.setMapType(param.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(param.getCampCode());
        campCodeList.add(CampEnum.ADMIN.getCode());
        pushDTO.setCampCodeList(campCodeList);
        pushDTO.setPushData(processReportSaveReqVO);
        pushDTO.setPushCode(WebsocketCodeEnum.PROCESS_REPORT.getCode());
        pushService.pushData(pushDTO);
    }


    /**
     * 获取士气值的战斗能力
     * @param moraleValue 士气
     */
    protected double getCombatCapabilityFactor(int moraleValue) {
        if (moraleValue >= 0) {
            return 1.0;
        }
        if (moraleValue == -1) {
            return 0.9;
        }
        if (moraleValue == -2) {
            return 0.7;
        }
        if (moraleValue == -3) {
            return 0.5;
        }
        if (moraleValue == -4) {
            return 0.3;
        }
        return 0.0;
    }
}
