package com.rq.satellite.module.bq.dal.mysql.scenariofsfile;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFilePageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioFsFileDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * 想定fs文件 Mapper
 *
 * @author bq科技
 */
@Mapper
public interface ScenarioFsFileMapper extends BaseMapperX<ScenarioFsFileDO> {

    default PageResult<ScenarioFsFileDO> selectPage(ScenarioFsFilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ScenarioFsFileDO>()
                .likeIfPresent(ScenarioFsFileDO::getFileName, reqVO.getFileName())
                .eqIfPresent(ScenarioFsFileDO::getHour, reqVO.getHour())
                .eqIfPresent(ScenarioFsFileDO::getScenarioId, reqVO.getScenarioId())
                .likeIfPresent(ScenarioFsFileDO::getFileName, reqVO.getFileName())
                .betweenIfPresent(ScenarioFsFileDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ScenarioFsFileDO::getId));
    }

    default void deleteByScenarioIdAndMapType(Long scenarioId, String mapType) {
        delete(new LambdaQueryWrapperX<ScenarioFsFileDO>().eq(ScenarioFsFileDO::getScenarioId, scenarioId)
                .eq(ScenarioFsFileDO::getMapType, mapType));
    }

    default List<ScenarioFsFileDO> selectIdAndHourAndMapTypeByScenarioId(Long scenarioId) {
        return selectList(new LambdaQueryWrapperX<ScenarioFsFileDO>()
                .select(ScenarioFsFileDO::getId, ScenarioFsFileDO::getFileName,
                        ScenarioFsFileDO::getHour,
                        ScenarioFsFileDO::getMapType)
                .eq(ScenarioFsFileDO::getScenarioId, scenarioId));
    }

    default List<ScenarioFsFileDO> selectByScenarioId(Long scenarioId) {
        return selectList(new LambdaQueryWrapperX<ScenarioFsFileDO>()
                .eq(ScenarioFsFileDO::getScenarioId, scenarioId));
    }


}