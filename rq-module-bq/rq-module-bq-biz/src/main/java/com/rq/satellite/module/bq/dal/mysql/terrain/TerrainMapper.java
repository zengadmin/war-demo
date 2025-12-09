package com.rq.satellite.module.bq.dal.mysql.terrain;

import java.util.*;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.terrain.TerrainDO;
import org.apache.ibatis.annotations.Mapper;
import com.rq.satellite.module.bq.controller.admin.terrain.vo.*;

/**
 * 地形设置 Mapper
 *
 * @author admin
 */
@Mapper
public interface TerrainMapper extends BaseMapperX<TerrainDO> {

    default PageResult<TerrainDO> selectPage(TerrainPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TerrainDO>()
                .eqIfPresent(TerrainDO::getColor, reqVO.getColor())
                .eqIfPresent(TerrainDO::getRenderMethod, reqVO.getRenderMethod())
                .eqIfPresent(TerrainDO::getElevation, reqVO.getElevation())
                .eqIfPresent(TerrainDO::getTerrainCode, reqVO.getTerrainCode())
                .eqIfPresent(TerrainDO::getMapType, reqVO.getMapType())
                .likeIfPresent(TerrainDO::getTerrain, reqVO.getTerrain())
                .betweenIfPresent(TerrainDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(TerrainDO::getId));
    }

    default List<TerrainDO> listAll(TerrainRespVO req){
        return selectList(new LambdaQueryWrapperX<TerrainDO>()
                .likeIfPresent(TerrainDO::getTerrain, req.getTerrain())
                .eqIfPresent(TerrainDO::getColor, req.getColor())
                .eqIfPresent(TerrainDO::getMapType, req.getMapType())
                .eqIfPresent(TerrainDO::getRenderMethod, req.getRenderMethod())
                .eqIfPresent(TerrainDO::getElevation, req.getElevation())
                .eqIfPresent(TerrainDO::getTerrainCode, req.getTerrainCode())
                .orderByAsc(TerrainDO::getSort, TerrainDO::getSort)
        );
    }
}