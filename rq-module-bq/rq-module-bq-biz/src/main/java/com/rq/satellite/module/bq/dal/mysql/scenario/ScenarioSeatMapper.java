package com.rq.satellite.module.bq.dal.mysql.scenario;

import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioSeatDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 想定席位 Mapper
 *
 * @author admin
 */
@Mapper
public interface ScenarioSeatMapper extends BaseMapperX<ScenarioSeatDO> {

    void deleteByScenarioIdAndSeatId(@Param("scenarioId") Long scenarioId, @Param("seatId") Long seatId);

    default List<ScenarioSeatDO> selectSeatByScenarioIdAndMapType(Long scenarioId, String mapType) {
        return selectList(ScenarioSeatDO::getScenarioId, scenarioId, ScenarioSeatDO::getMapType, mapType);
    }

    default List<ScenarioSeatDO> selectSeatByScenarioId(Long scenarioId) {
        return selectList(ScenarioSeatDO::getScenarioId, scenarioId);
    }

    void deleteByScenarioIdAndMapType(@Param("scenarioId") Long scenarioId, @Param("mapType") String mapType);
}