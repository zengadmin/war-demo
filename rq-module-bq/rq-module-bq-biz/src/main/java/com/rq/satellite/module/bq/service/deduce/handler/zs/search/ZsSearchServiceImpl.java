package com.rq.satellite.module.bq.service.deduce.handler.zs.search;

import cn.hutool.core.collection.CollUtil;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.engine.model.dto.DeductionCacheDTO;
import com.rq.satellite.module.bq.enums.*;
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
public class ZsSearchServiceImpl implements ZsSearchService {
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
        // 地图id
        Long mapId = deduction.getDeductionType() != null && deduction.getDeductionType().equals(DeductionTypeEnum.ZS.getCode()) ? process.getZsMapId() : process.getZyMapId();

        ProcessChessSaveReqVO processChessSaveReqVO = new ProcessChessSaveReqVO();
        processChessSaveReqVO.setProcessId(deduction.getProcessId());
        processChessSaveReqVO.setMapType(deduction.getDeductionType());
        processChessSaveReqVO.setDeathStatus(DeathStatusEnum.ALIVE.getCode());
        //  推演棋子列表
        List<ProcessChessDO> processChessList = processChessService.getProcessChessList(processChessSaveReqVO);
        if (processChessList == null || processChessList.isEmpty()) {
            return;
        }

        Map<String, List<ProcessChessDO>> campMap = processChessList.stream().collect(Collectors.groupingBy(ProcessChessDO::getCampCode));

        List<ProcessChessDO> redChessList = campMap.getOrDefault(CampEnum.RED.getCode(), Collections.emptyList());
        List<ProcessChessDO> blueChessList = campMap.getOrDefault(CampEnum.BLUE.getCode(), Collections.emptyList());

        Map<Long, ProcessChessDO> redSearchMap = new HashMap<>();
        Map<Long, ProcessChessDO> blueSearchMap = new HashMap<>();

        // 1. 获取本回合执行侦察射击的棋子 标记为侦察到
        List<ProcessChessDO> attackProcessChessList = processChessList.stream().filter(processChess -> ChessStatusEnums.ATTACK.getCode().equals(processChess.getStatus())).collect(Collectors.toList());

        for (ProcessChessDO processChess : attackProcessChessList) {
            if (CampEnum.RED.getCode().equals(processChess.getCampCode())) {
                blueSearchMap.put(processChess.getId(), processChess);
            } else {
                redSearchMap.put(processChess.getId(), processChess);
            }
        }

        // 2. 邻格的棋子标记为侦察到
        markAdjacentChess(redChessList, blueChessList, redSearchMap, blueSearchMap);

        // 3. 室内人员棋子标记为不可侦察
        Map<Long, ProcessChessDO> redRoomNotSearchMap = new HashMap<>();
        Map<Long, ProcessChessDO> blueRoomNotSearchMap = new HashMap<>();

        for (ProcessChessDO processChess : processChessList) {
            if (ChessSmallTypeEnums.isPersonal(processChess.getChessType())) {
                if (!redSearchMap.containsKey(processChess.getId()) && !blueSearchMap.containsKey(processChess.getId())) {
                    Hexagon hexagonByMap = HexagonUtil.getHexagonByMap(processChess.getHexId(), mapId);
                    if (hexagonByMap != null && (
                            TerrainEnum.ZS_PTSN.getCode().equals(hexagonByMap.getTerrainCode())
                            || TerrainEnum.ZS_JGSN.getCode().equals(hexagonByMap.getTerrainCode())
                            || TerrainEnum.ZS_PTSN_SCSS.getCode().equals(hexagonByMap.getTerrainCode())
                            || TerrainEnum.ZS_PTSN_CCSS.getCode().equals(hexagonByMap.getTerrainCode())
                    )) {
                        if (CampEnum.RED.getCode().equals(processChess.getCampCode())) {
                            redRoomNotSearchMap.put(processChess.getId(), processChess);
                        } else {
                            blueRoomNotSearchMap.put(processChess.getId(), processChess);
                        }
                    }
                }
            }
        }

        // 4. 全量侦察棋子
        performSearch(redChessList, blueChessList, redRoomNotSearchMap, blueRoomNotSearchMap, redSearchMap, blueSearchMap, mapId);
        performSearch(blueChessList, redChessList, blueRoomNotSearchMap, redRoomNotSearchMap, blueSearchMap, redSearchMap, mapId);
        List<Long> redSearchChessList = deduceSearchCacheService.getSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.RED.getCode());
        List<Long> blueSearchChessList = deduceSearchCacheService.getSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.BLUE.getCode());
        // 推送删除侦察效果
        pushDelSearchEffect(deduction, redSearchChessList, CampEnum.RED.getCode());
        pushDelSearchEffect(deduction, blueSearchChessList, CampEnum.BLUE.getCode());

        // 删除缓存上回合侦察棋子
        deduceSearchCacheService.delSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.RED.getCode());
        deduceSearchCacheService.delSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.BLUE.getCode());

        // 5. 红方添加侦察结果
        deduceSearchCacheService.addSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.RED.getCode(), redSearchMap.values().stream().map(ProcessChessDO::getId).collect(Collectors.toList()));
        // 6. 蓝方添加侦察结果
        deduceSearchCacheService.addSearchChess(process.getId(), deduction.getDeductionType(), CampEnum.BLUE.getCode(), blueSearchMap.values().stream().map(ProcessChessDO::getId).collect(Collectors.toList()));
        // 推送处理
        pushSearchEffect(deduction, redSearchMap, CampEnum.RED.getCode());
        pushSearchEffect(deduction, blueSearchMap, CampEnum.BLUE.getCode());
        // 7 更新棋子状态
        processChessService.updateProcessChessStatus(deduction.getProcessId(), deduction.getDeductionType());
    }

    /**
     * 4. 邻格棋子标记为侦察到
     * <p>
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
            for (ProcessChessDO blueChess : blueChessList) {
                if (blueChess.getHexId() == null || blueChess.getHexId().isEmpty()) {
                    continue;
                }
                int distance = HexagonUtil.distanceBetweenHexNums(redHexId, blueChess.getHexId());
                if (distance == 1) {
                    redSearchMap.put(blueChess.getId(), blueChess);
                }
            }
        }

        // 遍历蓝方棋子，检查周围是否有红方棋子
        for (ProcessChessDO blueChess : blueChessList) {
            String blueHexId = blueChess.getHexId();
            //未部署的棋子和外围棋子没有hexId
            if (blueHexId == null || blueHexId.isEmpty()) {
                continue;
            }
            for (ProcessChessDO redChess : redChessList) {
                if (redChess.getHexId() == null || redChess.getHexId().isEmpty()) {
                    continue;
                }
                int distance = HexagonUtil.distanceBetweenHexNums(blueHexId, redChess.getHexId());
                if (distance == 1) {
                    blueSearchMap.put(redChess.getId(), redChess);
                }
            }
        }
    }

    /**
     * 执行搜索逻辑，遍历搜索者列表，对每个搜索者在其搜索范围内查找目标
     *
     * @param searcherList             搜索者列表
     * @param targetList               目标列表
     * @param roomNotSearchMap         当前房间中不需要搜索的单位映射
     * @param oppositeRoomNotSearchMap 对方房间中不需要搜索的单位映射
     * @param searchMap                搜索结果映射，存储当前搜索到的目标
     * @param oppositeSearchMap        对方搜索结果映射，存储对方已搜索到的目标
     * @param mapId                    地图ID，用于视线检测
     */
    private void performSearch(List<ProcessChessDO> searcherList, List<ProcessChessDO> targetList, Map<Long, ProcessChessDO> roomNotSearchMap, Map<Long, ProcessChessDO> oppositeRoomNotSearchMap, Map<Long, ProcessChessDO> searchMap, Map<Long, ProcessChessDO> oppositeSearchMap, Long mapId) {
        // 遍历所有搜索者
        for (ProcessChessDO searcher : searcherList) {
            String searcherHexId = searcher.getHexId();

            if (searcherHexId == null || searcherHexId.isEmpty()) {
                continue;
            }
            int searchDistance = calculateSearchDistance(searcher);

            // 遍历所有目标，检查是否在搜索范围内
            for (ProcessChessDO target : targetList) {
                // 如果目标已在不需要搜索的列表中或已在对方搜索结果中，则跳过
                if (roomNotSearchMap.containsKey(target.getId()) || oppositeSearchMap.containsKey(target.getId())) {
                    continue;
                }
                if (target.getHexId() == null || target.getHexId().isEmpty()){
                    continue;
                }

                int distance = HexagonUtil.distanceBetweenHexNums(searcherHexId, target.getHexId());
                if (distance <= searchDistance) {
                    try {
                        // 检查视线是否可达，如果可达则将目标加入搜索结果
                        if (lineOfSight(searcherHexId, target.getHexId(), mapId)) {
                            searchMap.put(target.getId(), target);
                        }
                    } catch (Exception e) {
                        log.warn("检查视线时发生异常，searcherId={}, targetId={}, mapId={}", searcher.getId(), target.getId(), mapId, e);
                    }
                }
            }
        }
    }

    private int calculateSearchDistance(ProcessChessDO chess) {
        boolean isPersonal = ChessSmallTypeEnums.isPersonal(chess.getChessType());
        boolean isCar = ChessSmallTypeEnums.isCar(chess.getChessType());
        String status = chess.getStatus();

        if (isPersonal) {
            if (ChessStatusEnums.MOVE.getCode().equals(status)) {
                return 40;
            } else if (ChessStatusEnums.HIDE.getCode().equals(status)) {
                return 6;
            } else {
                return 20;
            }
        } else if (isCar) {
            if (ChessStatusEnums.MOVE.getCode().equals(status)) {
                return 80;
            } else {
                return 40;
            }
        }
        return 0;
    }

    /**
     * 判断两个六边形之间的路径是否通视
     *
     * @param hexNumA 起始六角格编号
     * @param hexNumB 目标六角格编号
     * @param mapId   地图ID
     * @return 是否通视
     */
    public static Boolean lineOfSight(String hexNumA, String hexNumB, Long mapId) {
        List<Hexagon> hexagons = HexagonUtil.hexagonBetweenHexNums(hexNumA, hexNumB);
        for (Hexagon hexagon : hexagons) {
            Hexagon hexagonByMap = HexagonUtil.getHexagonByMap(hexagon.getId(), mapId);
            // 如果地图中找不到该六边形，默认视为可通行（或根据业务决定）
            if (hexagonByMap == null) {
                continue; // 或者 return false; 视需求而定
            }
            String terrainCode = hexagonByMap.getTerrainCode();
            // 检查是否为阻挡视线的地形
            if (TerrainEnum.ZS_JZBY.getCode().equals(terrainCode)
                    || TerrainEnum.ZS_PTSN.getCode().equals(terrainCode)
                    || TerrainEnum.ZS_JGSN.getCode().equals(terrainCode)
                    || TerrainEnum.ZS_FWRK.getCode().equals(terrainCode)
                    || TerrainEnum.ZS_PTSN_SCSS.getCode().equals(terrainCode)
                    || TerrainEnum.ZS_PTSN_CCSS.getCode().equals(terrainCode)
                    || TerrainEnum.ZS_JZBY_CCSS.getCode().equals(terrainCode)
                    || TerrainEnum.ZS_JZBY_SCSS.getCode().equals(terrainCode)
            ) {
                return false; // 视线被阻挡
            }
        }
        return true; // 无障碍，视线通畅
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