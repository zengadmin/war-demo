package com.rq.satellite.module.bq.service.scenario;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.ScenarioPageReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.ScenarioRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.ScenarioSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioSeatDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 想定 Service 接口
 *
 * @author admin
 */
public interface ScenarioService {

    /**
     * 创建想定
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createScenario(@Valid ScenarioSaveReqVO createReqVO);



    /**
     * 复制想定
     *
     */
    Long copyScenario(ScenarioSaveReqVO createReqVO);

    /**
     * 更新想定
     *
     * @param updateReqVO 更新信息
     */
    void updateScenario(@Valid ScenarioSaveReqVO updateReqVO);

    /**
     * 删除想定
     *
     * @param id 编号
     */
    void deleteScenario(Long id);

    /**
     * 获得想定
     *
     * @param id 编号
     * @return 想定
     */
    ScenarioRespVO getScenario(Long id);

    /**
     * 获得想定分页
     *
     * @param pageReqVO 分页查询
     * @return 想定分页
     */
    PageResult<ScenarioRespVO> getScenarioPage(ScenarioPageReqVO pageReqVO);


//    /**
//     * 获得想定阵营
//     * @param scenarioId 想定Id
//     */
//    List<ScenarioCampDO> getScenarioCamp(Long scenarioId);

    /**
     * 发布想定
     *
     * @param createReqVO
     */
    void publishScenario(ScenarioSaveReqVO createReqVO);

//    /**
//     * 编辑棋子信息
//     */
//    void editScenarioChess(ScenarioSaveReqVO createReqVO);
//
//    /**
//     * 获得想定棋子
//     *
//     * @param scenarioId 想定Id
//     * @param mapType
//     */
//    ScenarioRespVO getScenarioChess(Long scenarioId, String mapType);

//    /**
//     * 编辑座位信息
//     */
//    void editScenarioSeat(ScenarioSaveReqVO updateReqVO);

    /**
     * 获得想定座位
     *
     * @param scenarioId 想定Id
     * @param mapType    地图类型，zs,zy
     */
    List<ScenarioSeatDO> getScenarioSeat(Long scenarioId, String mapType);

    /**
     * 获取想定席位
     *
     * @param scenarioId
     * @return:
     */
    List<ScenarioSeatDO> getScenarioSeatByScenarioId(Long scenarioId);


}
