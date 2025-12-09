package com.rq.satellite.module.bq.dal.mysql.scenario;

import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioCampDO;
import com.rq.satellite.module.bq.enums.EnableStatusEnum;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 想定阵营 Mapper
 *
 * @author admin
 */
@Mapper
public interface ScenarioCampMapper extends BaseMapperX<ScenarioCampDO> {


    default List<ScenarioCampDO> getScenarioCamp(Long scenarioId) {
        return selectList(new LambdaQueryWrapperX<ScenarioCampDO>()
                .eq(ScenarioCampDO::getScenarioId, scenarioId)
                .eq(ScenarioCampDO::getStatus, EnableStatusEnum.ENABLE.getValue())
        );
    }

    void deleteByScenarioIdAndNotInIds(@Param("scenarioId") Long scenarioId, @Param("ids") List<Long> ids);
}