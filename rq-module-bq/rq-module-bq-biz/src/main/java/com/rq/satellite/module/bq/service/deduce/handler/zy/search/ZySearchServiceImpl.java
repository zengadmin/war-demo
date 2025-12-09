package com.rq.satellite.module.bq.service.deduce.handler.zy.search;

import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.enums.CampEnum;
import com.rq.satellite.module.bq.enums.ChessSmallTypeEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import com.rq.satellite.module.bq.enums.WebsocketCodeEnum;
import com.rq.satellite.module.bq.service.deduce.cache.DeduceSearchCacheService;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.effect.SearchEffect;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.process.ProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ZySearchServiceImpl implements ZySearchService {
    @Resource
    private ProcessChessService processChessService;
    @Resource
    private ProcessService processService;
    @Resource
    private DeduceSearchCacheService deduceSearchCacheService;
    @Resource
    private PushService pushService;

    @Override
    public void search(DeductionCacheDTO deduction) {
        if (deduction == null || deduction.getProcessId() == null) {
            return;
        }
        ProcessDO process = processService.getProcess(deduction.getProcessId());
        if (process == null) {
            return;
        }
        ProcessChessSaveReqVO processChessSaveReqVO = new ProcessChessSaveReqVO();
        processChessSaveReqVO.setProcessId(deduction.getProcessId());
        processChessSaveReqVO.setMapType(deduction.getDeductionType());
        processChessSaveReqVO.setDeathStatus(DeathStatusEnum.ALIVE.getCode());

        // 获取当前推演中的存活棋子列表
        List<ProcessChessDO> processChessList = processChessService.getProcessChessList(processChessSaveReqVO);
        if (processChessList == null || processChessList.isEmpty()) {
            return;
        }

        // 按阵营分组棋子列表
        Map<String, List<ProcessChessDO>> campMap = processChessList.stream().collect(Collectors.groupingBy(ProcessChessDO::getCampCode));
        List<ProcessChessDO> redChessList = campMap.getOrDefault(CampEnum.RED.getCode(), Collections.emptyList());
        List<ProcessChessDO> blueChessList = campMap.getOrDefault(CampEnum.BLUE.getCode(), Collections.emptyList());

        // 初始化红蓝双方的棋子查找映射表
        Map<Long, ProcessChessDO> redSearchMap = new HashMap<>();
        Map<Long, ProcessChessDO> blueSearchMap = new HashMap<>();

        // 标记邻格的敌方棋子为被侦察到的状态
        markAdjacentChess(redChessList, blueChessList, redSearchMap, blueSearchMap);

        // 从缓存中获取上一回合红蓝双方的侦察棋子ID列表
        List<Long> redSearchChessList = deduceSearchCacheService.getSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.RED.getCode());
        List<Long> blueSearchChessList = deduceSearchCacheService.getSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.BLUE.getCode());

        // 推送删除上一回合的侦察效果
        pushDelSearchEffect(deduction, redSearchChessList, CampEnum.RED.getCode());
        pushDelSearchEffect(deduction, blueSearchChessList, CampEnum.BLUE.getCode());

        // 删除缓存中上一回合的侦察棋子记录
        deduceSearchCacheService.delSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.RED.getCode());
        deduceSearchCacheService.delSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.BLUE.getCode());

        // 将本回合新侦察到的红方棋子加入缓存
        deduceSearchCacheService.addSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.RED.getCode(),
                redSearchMap.values().stream().map(ProcessChessDO::getId).collect(Collectors.toList()));

        // 将本回合新侦察到的蓝方棋子加入缓存
        deduceSearchCacheService.addSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.BLUE.getCode(),
                blueSearchMap.values().stream().map(ProcessChessDO::getId).collect(Collectors.toList()));

        // 推送本回合新增的侦察效果给红方
        pushSearchEffect(deduction, redSearchMap, CampEnum.RED.getCode());

        // 推送本回合新增的侦察效果给蓝方
        pushSearchEffect(deduction, blueSearchMap, CampEnum.BLUE.getCode());
    }


    /**
     * 邻格棋子标记为侦察到
     * 该方法用于标记红蓝双方在相邻格子中的棋子，实现侦察功能。
     * 对于每个红方棋子，检查是否存在距离为1的蓝方棋子，如果存在则将该蓝方棋子加入红方的侦察范围；
     * 对于每个蓝方棋子，检查是否存在距离为1的红方棋子，如果存在则将该红方棋子加入蓝方的侦察范围。
     *
     * @param redChessList  红方棋子列表
     * @param blueChessList 蓝方棋子列表
     * @param redSearchMap  红方侦察到的棋子映射表，key为棋子ID，value为棋子对象
     * @param blueSearchMap 蓝方侦察到的棋子映射表，key为棋子ID，value为棋子对象
     */
    private void markAdjacentChess(List<ProcessChessDO> redChessList, List<ProcessChessDO> blueChessList, Map<Long, ProcessChessDO> redSearchMap, Map<Long, ProcessChessDO> blueSearchMap) {
        // 遍历红方棋子，检查周围是否有蓝方棋子
        for (ProcessChessDO redChess : redChessList) {
            String redHexId = redChess.getHexId();
            //未部署的棋子和外围棋子没有hexId
            if (redHexId == null || redHexId.isEmpty()) {
                continue;
            }
            boolean uavSearch = ChessSmallTypeEnums.isUavSearch(redChess.getChessType());
            Set<String> hexIdSet = null;
            if (uavSearch) {
                List<Hexagon> regionCube = HexagonUtil.getRegionCube(redHexId, 8);
                hexIdSet = regionCube.stream().map(Hexagon::getId).collect(Collectors.toSet());
            }

            for (ProcessChessDO blueChess : blueChessList) {
                if (blueChess.getHexId() == null || blueChess.getHexId().isEmpty()) {
                    continue;
                }
                int distance = HexagonUtil.distanceBetweenHexNums(redHexId, blueChess.getHexId());
                if (distance == 1) {
                    redSearchMap.put(blueChess.getId(), blueChess);
                }

                if (hexIdSet != null) {
                    // 无人机侦察
                    if (hexIdSet.contains(blueChess.getHexId())) {
                        // 敌方在无人机侦察范围内
                        redSearchMap.put(blueChess.getId(), blueChess);
                    }

                }
            }
        }

        // 遍历蓝方棋子，检查周围是否有红方棋子
        for (ProcessChessDO blueChess : blueChessList) {
            String blueHexId = blueChess.getHexId();
            if (blueHexId == null || blueHexId.isEmpty()) {
                continue;
            }
            boolean uavSearch = ChessSmallTypeEnums.isUavSearch(blueChess.getChessType());
            Set<String> hexIdSet = null;
            if (uavSearch) {
                List<Hexagon> regionCube = HexagonUtil.getRegionCube(blueHexId, 8);
                hexIdSet = regionCube.stream().map(Hexagon::getId).collect(Collectors.toSet());
            }
            for (ProcessChessDO redChess : redChessList) {
                if (redChess.getHexId() == null || redChess.getHexId().isEmpty()) {
                    continue;
                }
                int distance = HexagonUtil.distanceBetweenHexNums(blueHexId, redChess.getHexId());
                if (distance == 1) {
                    blueSearchMap.put(redChess.getId(), redChess);
                }
                if (hexIdSet != null) {
                    // 无人机侦察
                    if (hexIdSet.contains(redChess.getHexId())) {
                        // 敌方在无人机侦察范围内
                        blueSearchMap.put(redChess.getId(), redChess);
                    }
                }

            }
        }
    }


    public void pushSearchEffect(DeductionCacheDTO deduction, Map<Long, ProcessChessDO> searchMap, String campCode) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(deduction.getProcessId());
        pushDTO.setMapType(deduction.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(campCode);
        pushDTO.setCampCodeList(campCodeList);
        SearchEffect searchEffect = new SearchEffect();
        List<ProcessChessDO> list = new ArrayList<>(searchMap.values());
        searchEffect.setProcessChessDOList(list);
        pushDTO.setPushData(searchEffect);
        pushDTO.setPushCode(WebsocketCodeEnum.SEARCH_CHESS.getCode());
        pushService.pushData(pushDTO);

    }

    public void pushDelSearchEffect(DeductionCacheDTO deduction, List<Long> searchChessList, String campCode) {
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(deduction.getProcessId());
        pushDTO.setMapType(deduction.getDeductionType());
        List<String> campCodeList = new ArrayList<>();
        campCodeList.add(campCode);
        pushDTO.setCampCodeList(campCodeList);
        SearchEffect searchEffect = new SearchEffect();
        searchEffect.setProcessIdList(searchChessList);
        pushDTO.setPushData(searchEffect);
        pushDTO.setPushCode(WebsocketCodeEnum.SEARCH_CHESS_DEL.getCode());
        pushService.pushData(pushDTO);

    }
}