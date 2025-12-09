package com.rq.satellite.module.bq.dal.mysql.scenario;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioDO;
import com.rq.satellite.module.bq.enums.EnableStatusEnum;
import org.apache.ibatis.annotations.Mapper;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.*;

/**
 * 想定 Mapper
 *
 * @author admin
 */
@Mapper
public interface ScenarioMapper extends BaseMapperX<ScenarioDO> {

    default PageResult<ScenarioDO> selectPage(ScenarioPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ScenarioDO>()
                .likeIfPresent(ScenarioDO::getName, reqVO.getName())
                .eqIfPresent(ScenarioDO::getType, reqVO.getType())
                .eqIfPresent(ScenarioDO::getZsMapId, reqVO.getZsMapId())
                .eqIfPresent(ScenarioDO::getZyMapId, reqVO.getZyMapId())
                .eqIfPresent(ScenarioDO::getScenarioStatus, reqVO.getScenarioStatus())
                .betweenIfPresent(ScenarioDO::getStartTime, reqVO.getStartTime())
                .eqIfPresent(ScenarioDO::getSourceId, reqVO.getSourceId())
                .eqIfPresent(ScenarioDO::getZsChessPackageId, reqVO.getZsChessPackageId())
                .eqIfPresent(ScenarioDO::getZyChessPackageId, reqVO.getZyChessPackageId())
                .eqIfPresent(ScenarioDO::getAttachment, reqVO.getAttachment())
                .eqIfPresent(ScenarioDO::getRedHexId, reqVO.getRedHexId())
                .eqIfPresent(ScenarioDO::getBlueHexId, reqVO.getBlueHexId())
                .eqIfPresent(ScenarioDO::getStatus, reqVO.getStatus())
                .orderByDesc(ScenarioDO::getId));
    }


    default int publishScenario(Long id){
        return update(new ScenarioDO().setStatus(EnableStatusEnum.ENABLE.getValue()),
                new LambdaQueryWrapperX<ScenarioDO>()
                        .eq(ScenarioDO::getId, id)
                        .eq(ScenarioDO::getStatus, EnableStatusEnum.DISABLE.getValue())
        );
    }

}