package com.rq.satellite.module.bq.dal.mysql.scenario;

import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioChessDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 想定棋子 Mapper
 *
 * @author admin
 */
@Mapper
public interface ScenarioChessMapper extends BaseMapperX<ScenarioChessDO> {


    void deleteByScenarioId(@Param("scenarioId") Long scenarioId, @Param("mapType") String mapType, @Param("scenarioSeatId") Long scenarioSeatId);

    void deleteNotInIds(@Param("scenarioId") Long scenarioId, @Param("mapType") String mapType, @Param("scenarioSeatId") Long scenarioSeatId, @Param("idList") List<Long> idList);

    default List<ScenarioChessDO> selectChessByScenarioId(Long scenarioId, String mapType) {
        return selectList(new LambdaQueryWrapperX<ScenarioChessDO>()
                .eq(ScenarioChessDO::getScenarioId, scenarioId)
                .eq(ScenarioChessDO::getMapType, mapType)
        );
    }
}