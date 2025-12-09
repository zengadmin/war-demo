package com.rq.satellite.module.bq.service.scenario;

import cn.hutool.core.collection.CollUtil;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.*;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.camp.ScenarioCampSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.chess.ScenarioChessRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.chess.ScenarioChessSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.seat.ScenarioSeatRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.seat.ScenarioSeatSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.*;
import com.rq.satellite.module.bq.dal.mysql.scenario.*;
import com.rq.satellite.module.bq.dal.mysql.scenariofsfile.ScenarioFsFileMapper;
import com.rq.satellite.module.bq.enums.CampEnum;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.enums.EnableStatusEnum;
import com.rq.satellite.module.system.api.user.AdminUserApi;
import com.rq.satellite.module.system.api.user.dto.AdminUserRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;

/**
 * 想定 Service 实现类
 *
 * @author admin
 */
@Service
@Validated
@Slf4j
public class ScenarioServiceImpl implements ScenarioService {

    @Resource
    private ScenarioMapper scenarioMapper;
    @Resource
    private ScenarioCampMapper scenarioCampMapper;
    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private ScenarioChessMapper scenarioChessMapper;


    @Resource
    private ScenarioSeatMapper scenarioSeatMapper;

    @Resource
    private ScenarioSeatChessMapper scenarioSeatChessMapper;

    @Resource
    private ScenarioFsFileMapper scenarioFsFileMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createScenario(ScenarioSaveReqVO createReqVO) {

        // 插入
        ScenarioDO scenario = BeanUtils.toBean(createReqVO, ScenarioDO.class);
        scenario.setStatus(EnableStatusEnum.DISABLE.getValue());
        scenarioMapper.insert(scenario);
        createReqVO.setId(scenario.getId());

        editExtraConfig(createReqVO);
        // 返回
        return scenario.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyScenario(ScenarioSaveReqVO createReqVO) {
        Long id = createReqVO.getId();
        if (id == null) {
            throw  exception(COMMON_ERROR, "参数错误，想定id不存在");
        }
        String name = createReqVO.getName();
        if (name == null) {
            throw  exception(COMMON_ERROR, "参数错误，想定名称不存在");
        }
        ScenarioDO scenario = scenarioMapper.selectById(id);
        if (scenario == null) {
            throw  exception(COMMON_ERROR, "复制的想定不存在");
        }
        scenario.setId(null).setCreator(null).setCreateTime(null).setUpdater(null).setUpdateTime(null);

        ScenarioRespVO scenarioRespVO = getScenario(id);
        ScenarioSaveReqVO saveReqVO = BeanUtils.toBean(scenarioRespVO, ScenarioSaveReqVO.class);
        saveReqVO.setName(name);
        ScenarioExtraRespVO zsConfig = scenarioRespVO.getZsConfig();
        saveReqVO.setZsConfig(handleConfigToSave(zsConfig));
        saveReqVO.setZyConfig(handleConfigToSave(scenarioRespVO.getZyConfig())) ;

        Long newId = createScenario(saveReqVO);


        // 处理物质数据
        List<ScenarioFsFileDO> fileList = scenarioFsFileMapper.selectByScenarioId(id);
        if (CollUtil.isNotEmpty(fileList)){
            for (ScenarioFsFileDO fileDO : fileList) {
                fileDO.setId(null).setScenarioId(newId);
            }
            scenarioFsFileMapper.insert(fileList);
        }

        return newId;
    }

    private static ScenarioExtraSaveReqVO handleConfigToSave(ScenarioExtraRespVO zsConfig) {
        List<ScenarioSeatRespVO> seatsRed = zsConfig.getSeatsRed();
        if (CollUtil.isNotEmpty(seatsRed)){
            seatsRed.forEach(seat -> {
                seat.setId(null);
            });
        }
        List<ScenarioSeatRespVO> seatsBlue = zsConfig.getSeatsBlue();
        if (CollUtil.isNotEmpty(seatsBlue)){
            seatsBlue.forEach(seat -> {
                seat.setId(null);
            });
        }
        List<ScenarioChessRespVO> scenarioChessRed = zsConfig.getScenarioChessRed();
        removeScenarioChessId(scenarioChessRed);
        List<ScenarioChessRespVO> scenarioChessBlue = zsConfig.getScenarioChessBlue();
        removeScenarioChessId(scenarioChessBlue);
        List<ScenarioChessRespVO> scenarioOutChessRed = zsConfig.getScenarioOutChessRed();
        removeScenarioChessId(scenarioOutChessRed);
        List<ScenarioChessRespVO> scenarioOutChessBlue = zsConfig.getScenarioOutChessBlue();
        removeScenarioChessId(scenarioOutChessBlue);

        ScenarioExtraSaveReqVO config = new ScenarioExtraSaveReqVO();
        config.setScenarioChessRed(BeanUtils.toBean(scenarioChessRed, ScenarioChessSaveReqVO.class));
        config.setScenarioChessBlue(BeanUtils.toBean(scenarioChessBlue, ScenarioChessSaveReqVO.class));
        config.setScenarioOutChessRed(BeanUtils.toBean(scenarioOutChessRed, ScenarioChessSaveReqVO.class));
        config.setScenarioOutChessBlue(BeanUtils.toBean(scenarioOutChessBlue, ScenarioChessSaveReqVO.class));


        config.setSeatsRed(BeanUtils.toBean(seatsRed, ScenarioSeatSaveReqVO.class));
        config.setSeatsBlue(BeanUtils.toBean(seatsBlue, ScenarioSeatSaveReqVO.class));

        return config;
    }

    private static void removeScenarioChessId(List<ScenarioChessRespVO> scenarioChessRed) {
        if (scenarioChessRed == null) {
            return;
        }
        for (ScenarioChessRespVO vo : scenarioChessRed) {
            vo.setId(null);
        }
    }


    private void editExtraConfig(ScenarioSaveReqVO createReqVO) {
        ScenarioExtraSaveReqVO zsConfig = createReqVO.getZsConfig();
        ScenarioExtraSaveReqVO zyConfig = createReqVO.getZyConfig();
        // 阵营配置
//        editCamp(createReqVO);

        // 席位配置和棋子部署
        List<ScenarioSeatSaveReqVO> zsScenarioSeats = zsConfig.getSeats();
        List<ScenarioChessSaveReqVO> zsScenarioChess = zsConfig.getScenarioChess();
        editScenarioSeat(createReqVO.getId(), DeductionTypeEnum.ZS.getCode(), zsScenarioSeats, zsScenarioChess);
        List<ScenarioSeatSaveReqVO> zyScenarioSeats = zyConfig.getSeats();
        List<ScenarioChessSaveReqVO> zyScenarioChess = zyConfig.getScenarioChess();
        editScenarioSeat(createReqVO.getId(), DeductionTypeEnum.ZY.getCode(), zyScenarioSeats, zyScenarioChess);

        // 保存物质数据
        saveFsData(createReqVO);
    }

    private void saveFsData(ScenarioSaveReqVO createReqVO) {
        Boolean zyFsFileUpdate = createReqVO.getZyFsFileUpdate();
        if (Boolean.TRUE.equals(zyFsFileUpdate)) {
            scenarioFsFileMapper.deleteByScenarioIdAndMapType(createReqVO.getId(), DeductionTypeEnum.ZY.getCode());
            Map<Double, Map<String, Double>> hexagonData = createReqVO.getZyHexagonData();
            insertFsData(hexagonData, createReqVO, DeductionTypeEnum.ZY, createReqVO.getZyFsFileName());
        }
        Boolean zsFsFileUpdate = createReqVO.getZsFsFileUpdate();
        if (Boolean.TRUE.equals(zsFsFileUpdate)) {
            scenarioFsFileMapper.deleteByScenarioIdAndMapType(createReqVO.getId(), DeductionTypeEnum.ZS.getCode());
            Map<Double, Map<String, Double>> hexagonData = createReqVO.getZsHexagonData();
            insertFsData(hexagonData, createReqVO, DeductionTypeEnum.ZS, createReqVO.getZsFsFileName());
        }
    }

    private void insertFsData(Map<Double, Map<String, Double>> hexagonData, ScenarioSaveReqVO createReqVO,
                              DeductionTypeEnum deductionTypeEnum, String createReqVO1) {
        if (CollUtil.isNotEmpty(hexagonData)) {
            List<ScenarioFsFileDO> list = new ArrayList<>();
            hexagonData.forEach((hour, data) -> {
                ScenarioFsFileDO scenarioFsFileDO = new ScenarioFsFileDO();
                scenarioFsFileDO.setScenarioId(createReqVO.getId()).setMapType(deductionTypeEnum.getCode())
                        .setHour(hour).setFileName(createReqVO1)
                        .setFsData(data);
                // 求data的最大和最小值
                Collection<Double> values = data.values();
                Double max = CollUtil.max(values);
                Double min = CollUtil.min(values);
                scenarioFsFileDO.setMaxValue(max).setMinValue(min);
                list.add(scenarioFsFileDO);
            });
            scenarioFsFileMapper.insert(list);
        }
    }


    private void editCamp(ScenarioSaveReqVO createReqVO) {
        ScenarioExtraSaveReqVO zsConfig = createReqVO.getZsConfig();
        ScenarioExtraSaveReqVO zyConfig = createReqVO.getZyConfig();
        List<ScenarioCampSaveReqVO> zsScenarioCamps = zsConfig.getScenarioCamps();
        List<ScenarioCampSaveReqVO> zyScenarioCamps = zyConfig.getScenarioCamps();
        if (CollUtil.isEmpty(zsScenarioCamps) && CollUtil.isEmpty(zyScenarioCamps)) {
            return;
        }

        List<ScenarioCampSaveReqVO> all = new ArrayList<>();
        all.addAll(zsScenarioCamps);
        all.addAll(zyScenarioCamps);

        for (ScenarioCampSaveReqVO camp : zsScenarioCamps) {
            camp.setMapType(DeductionTypeEnum.ZS.getCode())
                    .setScenarioId(createReqVO.getId());
        }
        for (ScenarioCampSaveReqVO camp : zyScenarioCamps) {
            camp.setMapType(DeductionTypeEnum.ZY.getCode())
                    .setScenarioId(createReqVO.getId());
        }

        scenarioCampMapper.deleteByScenarioIdAndNotInIds(createReqVO.getId(),
                all.stream().map(ScenarioCampSaveReqVO::getId).collect(Collectors.toList()));
        editScenarioCamp(all);
    }

    private void editScenarioCamp(List<ScenarioCampSaveReqVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        // 此处阵营只有红蓝方
        scenarioCampMapper.insertOrUpdate(BeanUtils.toBean(list, ScenarioCampDO.class));
    }

    private void editScenarioChess(Long scenarioId, String mapType, Long scenarioSeatId, List<ScenarioChessSaveReqVO> list) {

        if (CollUtil.isEmpty(list)) {
            // 删除
            scenarioChessMapper.deleteByScenarioId(scenarioId, mapType, scenarioSeatId);
            return;
        }
        for (ScenarioChessSaveReqVO saveReqVO : list) {
            saveReqVO.setScenarioId(scenarioId);
            saveReqVO.setMapType(mapType);
            Assert.notNull(saveReqVO.getChessId(), "棋子ID不能为空");
            Assert.notNull(saveReqVO.getCampCode(), "棋子阵营不能为空");

        }
        // 首先删除不存在的
        List<Long> idList = list.stream().map(ScenarioChessSaveReqVO::getId).filter(Objects::nonNull).collect(Collectors.toList());
        scenarioChessMapper.deleteNotInIds(scenarioId, mapType, scenarioSeatId, idList);
        scenarioChessMapper.insertOrUpdate(BeanUtils.toBean(list, ScenarioChessDO.class));
    }

    private void editScenarioSeat(Long scenarioId, String mapType, List<ScenarioSeatSaveReqVO> seats,
                                  List<ScenarioChessSaveReqVO> scenarioChess) {
        for (ScenarioSeatSaveReqVO saveReqVO : seats) {
            saveReqVO.setScenarioId(scenarioId);
            saveReqVO.setMapType(mapType);
            Assert.notNull(saveReqVO.getCampCode(), "席位阵营不能为空");
        }
        scenarioSeatMapper.deleteByScenarioIdAndMapType(scenarioId, mapType);
//        scenarioSeatChessMapper.deleteByScenarioIdAndMapType(scenarioId, mapType);


        for (ScenarioSeatSaveReqVO seat : seats) {
            ScenarioSeatDO seatDO = BeanUtils.toBean(seat, ScenarioSeatDO.class);
            seatDO.setMapType(seat.getMapType());
            scenarioSeatMapper.insert(seatDO);
            List<String> scenarioChessTreeId = seat.getScenarioChessTreeId();


            if (scenarioChessTreeId != null && !scenarioChessTreeId.isEmpty()) {
                Map<String, ScenarioChessSaveReqVO> cacheMap = scenarioChess.stream()
                        .collect(Collectors.toMap(ScenarioChessSaveReqVO::getTreeId, Function.identity()));

                List<ScenarioChessSaveReqVO> collect = new ArrayList<>();
                for (String treeId : scenarioChessTreeId) {
                    ScenarioChessSaveReqVO chess = cacheMap.get(treeId);
                    if (chess == null) {
                        log.warn("[席位设置]没有找到对应的棋子树ID：{}", treeId);
                        continue;
                    }
                    chess.setScenarioSeatId(seatDO.getId());
                    collect.add(chess);
//                    ScenarioSeatChessDO seatChess = ScenarioSeatChessDO.builder()
//                            .scenarioId(scenarioId).seatId(seatDO.getId())
//                            .mapType(seat.getMapType())
//                            .scenarioChessId(chessId)
//                            .treeId(treeId).build();
//                    collect.add(seatChess);

                }
                editScenarioChess(scenarioId, mapType, seatDO.getId(), collect);
//                scenarioSeatChessMapper.insert(collect);
            }
        }
    }


    @Override
    public void publishScenario(ScenarioSaveReqVO createReqVO) {
        int published = scenarioMapper.publishScenario(createReqVO.getId());
        if (published == 0) {
            throw exception(OPERATION_ERROR);
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScenario(ScenarioSaveReqVO updateReqVO) {
        // 校验存在
        validateScenarioExists(updateReqVO.getId());
        // 更新
        ScenarioDO updateObj = BeanUtils.toBean(updateReqVO, ScenarioDO.class);
        scenarioMapper.updateById(updateObj);
        editExtraConfig(updateReqVO);
    }

    @Override
    public void deleteScenario(Long id) {
        // 校验存在
        validateScenarioExists(id);
        // 删除
        scenarioMapper.deleteById(id);
    }

    private ScenarioDO validateScenarioExists(Long id) {
        ScenarioDO scenarioDO = scenarioMapper.selectById(id);
        if (scenarioDO == null) {
            throw exception(SCENARIO_NOT_EXISTS);
        }
        return scenarioDO;
    }

    @Override
    public ScenarioRespVO getScenario(Long id) {
        ScenarioDO scenarioDO = scenarioMapper.selectById(id);
        if (scenarioDO == null) {
            throw exception(SCENARIO_NOT_EXISTS);
        }
        ScenarioRespVO respVO = BeanUtils.toBean(scenarioDO, ScenarioRespVO.class);
        ScenarioExtraRespVO zsConfig = new ScenarioExtraRespVO();
        ScenarioExtraRespVO zyConfig = new ScenarioExtraRespVO();

        // 阵营列表
//        fillCampInfo(id, zsConfig, zyConfig);
        // 棋子部署
        fillChessList(id, zsConfig, DeductionTypeEnum.ZS.getCode());
        fillChessList(id, zyConfig, DeductionTypeEnum.ZY.getCode());

        // 席位列表
        fillSeatInfo(id, zsConfig, DeductionTypeEnum.ZS.getCode());
        fillSeatInfo(id, zyConfig, DeductionTypeEnum.ZY.getCode());
        respVO.setZsConfig(zsConfig).setZyConfig(zyConfig);

        return respVO;
    }

    private void fillSeatInfo(Long id, ScenarioExtraRespVO config, String mapType) {
        List<ScenarioSeatDO> scenarioSeatDO = scenarioSeatMapper.selectSeatByScenarioIdAndMapType(id, mapType);
        List<ScenarioSeatRespVO> seats = BeanUtils.toBean(scenarioSeatDO, ScenarioSeatRespVO.class);
        if (seats != null && !seats.isEmpty()) {
            config.setSeatsRed(seats.stream()
                    .filter(chess -> CampEnum.RED.getCode().equals(chess.getCampCode()))
                    .collect(Collectors.toList()));
            config.setSeatsBlue(seats.stream()
                    .filter(chess -> CampEnum.BLUE.getCode().equals(chess.getCampCode()))
                    .collect(Collectors.toList()));
            List<ScenarioChessDO> scenarioChessList = scenarioChessMapper.selectChessByScenarioId(id, mapType);
            // 根据seatId分组
            Map<Long, List<ScenarioChessDO>> seatChessMap = scenarioChessList.stream().collect(Collectors.groupingBy(ScenarioChessDO::getScenarioSeatId));
            for (ScenarioSeatRespVO vo : seats) {
                List<ScenarioChessDO> list = seatChessMap.get(vo.getId());
                if (list != null && !list.isEmpty()) {
                    vo.setScenarioChessTreeId(list.stream().map(ScenarioChessDO::getTreeId).collect(Collectors.toList()));
                    vo.setScenarioChessId(list.stream().map(ScenarioChessDO::getChessId).collect(Collectors.toList()));
                }
            }
//            List<ScenarioSeatChessDO> seatChessList = scenarioSeatChessMapper.selectSeatChessByScenarioIdAndMapType(id, mapType);
//            // 根据seatId分组
//            Map<Long, List<ScenarioSeatChessDO>> seatChessMap = seatChessList.stream().collect(Collectors.groupingBy(ScenarioSeatChessDO::getSeatId));
//            for (ScenarioSeatRespVO vo : seats) {
//                List<ScenarioSeatChessDO> list = seatChessMap.get(vo.getId());
//                if (list != null && !list.isEmpty()) {
//                    vo.setScenarioChessTreeId(list.stream().map(ScenarioSeatChessDO::getTreeId).collect(Collectors.toList()));
//                    vo.setScenarioChessId(list.stream().map(ScenarioSeatChessDO::getScenarioChessId).collect(Collectors.toList()));
//                }
//            }
        }
    }

//    private void fillCampInfo(Long id, ScenarioExtraRespVO zsConfig, ScenarioExtraRespVO zyConfig) {
//        List<ScenarioCampDO> scenarioCampsDO = scenarioCampMapper.getScenarioCamp(id);
//        List<ScenarioCampRespVO> scenarioCamps = BeanUtils.toBean(scenarioCampsDO, ScenarioCampRespVO.class);
//        if (scenarioCamps != null && !scenarioCamps.isEmpty()) {
//            for (ScenarioCampRespVO camp : scenarioCamps) {
//                if (DeductionTypeEnum.ZS.getCode().equals(camp.getMapType())) {
//                    if (CampEnum.RED.getCode().equals(camp.getCode())) {
//                        zsConfig.setScenarioCampsRed(camp);
//                    } else if (CampEnum.BLUE.getCode().equals(camp.getCode())) {
//                        zsConfig.setScenarioCampsBlue(camp);
//                    }
//                }
//                if (DeductionTypeEnum.ZY.getCode().equals(camp.getMapType())) {
//                    if (CampEnum.RED.getCode().equals(camp.getCode())) {
//                        zyConfig.setScenarioCampsRed(camp);
//                    } else if (CampEnum.BLUE.getCode().equals(camp.getCode())) {
//                        zyConfig.setScenarioCampsBlue(camp);
//                    }
//                }
//            }
//        }
//    }

    private void fillChessList(Long id, ScenarioExtraRespVO config, String mapType) {
        List<ScenarioChessDO> scenarioChessDO = scenarioChessMapper.selectChessByScenarioId(id, mapType);
        List<ScenarioChessRespVO> scenarioChess = BeanUtils.toBean(scenarioChessDO, ScenarioChessRespVO.class);
        if (scenarioChess != null && !scenarioChess.isEmpty()) {
            List<ScenarioChessRespVO> redList = scenarioChess.stream()
                    .filter(chess -> CampEnum.RED.getCode().equals(chess.getCampCode()))
                    .collect(Collectors.toList());
            config.setScenarioChessRed(redList.stream()
                    .filter(chess -> chess.getIsDeploy() == 1).collect(Collectors.toList()));
            config.setScenarioOutChessRed(redList.stream()
                    .filter(chess -> chess.getIsDeploy() == 0).collect(Collectors.toList()));

            List<ScenarioChessRespVO> blue = scenarioChess.stream()
                    .filter(chess -> CampEnum.BLUE.getCode().equals(chess.getCampCode()))
                    .collect(Collectors.toList());


            config.setScenarioChessBlue(blue.stream()
                    .filter(chess -> chess.getIsDeploy() == 1).collect(Collectors.toList()));
            config.setScenarioOutChessBlue(blue.stream()
                    .filter(chess -> chess.getIsDeploy() == 0).collect(Collectors.toList()));
        }
    }

    @Override
    public PageResult<ScenarioRespVO> getScenarioPage(ScenarioPageReqVO pageReqVO) {
        PageResult<ScenarioDO> result = scenarioMapper.selectPage(pageReqVO);
        PageResult<ScenarioRespVO> pageResult = BeanUtils.toBean(result, ScenarioRespVO.class);
        Map<String, String> userMap = new HashMap<>();
        pageResult.getList().forEach(item -> {
            String creator = item.getCreator();
            if (creator != null && !creator.isEmpty()) {
                String name = userMap.get(creator);
                if (name == null) {
                    AdminUserRespDTO user = adminUserApi.getUser(Long.parseLong(creator));
                    if (user != null) {
                        name = user.getNickname();
                        userMap.put(creator, name);
                    }
                }
                item.setCreator(name);
            }
//            List<ScenarioCampDO> scenarioCamp = scenarioCampMapper.getScenarioCamp(item.getId());
//            item.setScenarioCamps(BeanUtils.toBean(scenarioCamp, ScenarioCampRespVO.class));
        });
        return pageResult;
    }

    @Override
    public List<ScenarioSeatDO> getScenarioSeat(Long scenarioId, String mapType) {
        return scenarioSeatMapper.selectSeatByScenarioIdAndMapType(scenarioId, mapType);
    }

    @Override
    public List<ScenarioSeatDO> getScenarioSeatByScenarioId(Long scenarioId) {
        return scenarioSeatMapper.selectSeatByScenarioId(scenarioId);
    }
}