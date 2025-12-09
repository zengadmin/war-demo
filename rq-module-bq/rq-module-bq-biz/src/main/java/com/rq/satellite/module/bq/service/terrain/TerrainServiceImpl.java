package com.rq.satellite.module.bq.service.terrain;

import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.rq.satellite.module.bq.controller.admin.terrain.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.terrain.TerrainDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.util.object.BeanUtils;

import com.rq.satellite.module.bq.dal.mysql.terrain.TerrainMapper;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;

/**
 * 地形设置 Service 实现类
 *
 * @author admin
 */
@Service
@Validated
public class TerrainServiceImpl implements TerrainService {

    @Resource
    private TerrainMapper terrainMapper;

    @Override
    public Long createTerrain(TerrainSaveReqVO createReqVO) {
        // 插入
        TerrainDO terrain = BeanUtils.toBean(createReqVO, TerrainDO.class);
        terrainMapper.insert(terrain);
        // 返回
        return terrain.getId();
    }

    @Override
    public void updateTerrain(TerrainSaveReqVO updateReqVO) {
        // 校验存在
        validateTerrainExists(updateReqVO.getId());
        // 更新
        TerrainDO updateObj = BeanUtils.toBean(updateReqVO, TerrainDO.class);
        terrainMapper.updateById(updateObj);
    }

    @Override
    public void deleteTerrain(Long id) {
        // 校验存在
        validateTerrainExists(id);
        // 删除
        terrainMapper.deleteById(id);
    }

    private void validateTerrainExists(Long id) {
        if (terrainMapper.selectById(id) == null) {
            throw exception(TERRAIN_NOT_EXISTS);
        }
    }

    @Override
    public TerrainDO getTerrain(Long id) {
        return terrainMapper.selectById(id);
    }

    @Override
    public PageResult<TerrainDO> getTerrainPage(TerrainPageReqVO pageReqVO) {
        return terrainMapper.selectPage(pageReqVO);
    }

    @Override
    public List<TerrainDO> list(TerrainRespVO req) {
        return terrainMapper.listAll(req);
    }
}