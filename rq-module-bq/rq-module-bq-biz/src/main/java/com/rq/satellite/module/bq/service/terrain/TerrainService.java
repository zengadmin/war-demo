package com.rq.satellite.module.bq.service.terrain;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.terrain.vo.TerrainPageReqVO;
import com.rq.satellite.module.bq.controller.admin.terrain.vo.TerrainRespVO;
import com.rq.satellite.module.bq.controller.admin.terrain.vo.TerrainSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.terrain.TerrainDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 地形设置 Service 接口
 *
 * @author admin
 */
public interface TerrainService {

    /**
     * 创建地形设置
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTerrain(@Valid TerrainSaveReqVO createReqVO);

    /**
     * 更新地形设置
     *
     * @param updateReqVO 更新信息
     */
    void updateTerrain(@Valid TerrainSaveReqVO updateReqVO);

    /**
     * 删除地形设置
     *
     * @param id 编号
     */
    void deleteTerrain(Long id);

    /**
     * 获得地形设置
     *
     * @param id 编号
     * @return 地形设置
     */
    TerrainDO getTerrain(Long id);

    /**
     * 获得地形设置分页
     *
     * @param pageReqVO 分页查询
     * @return 地形设置分页
     */
    PageResult<TerrainDO> getTerrainPage(TerrainPageReqVO pageReqVO);

    /**
     * 获得地形设置列表
     *
     * @return 地形设置列表
     */
    List<TerrainDO> list(TerrainRespVO req);
}