package com.rq.satellite.module.bq.dal.mysql.scenario;

import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioSeatChessDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 想定席位可控棋子 Mapper
 *
 * @author admin
 */
@Mapper
public interface ScenarioSeatChessMapper extends BaseMapperX<ScenarioSeatChessDO> {

    List<Long> selectScenarioChessIdByScenarioIdAndSeatId(@Param("scenarioId") Long scenarioId, @Param("seatId") Long seatId);

    default List<ScenarioSeatChessDO> selectSeatChessByScenarioIdAndMapType(Long id, String mapType) {
        return selectList(ScenarioSeatChessDO::getScenarioId, id, ScenarioSeatChessDO::getMapType, mapType);
    }

    void deleteByScenarioIdAndMapType(@Param("scenarioId") Long scenarioId, @Param("mapType") String mapType);
}