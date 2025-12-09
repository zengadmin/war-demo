package com.rq.satellite.module.bq.dal.mysql.map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rq.satellite.module.bq.controller.admin.map.dto.ChessboardMapDTO;
import com.rq.satellite.module.bq.controller.admin.map.vo.ChessboardMapVO;
import com.rq.satellite.module.bq.dal.dataobject.map.ChessboardMapDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 棋盘地图Mapper接口
 *
 * @author admin
 * @date 2025-09-16
 */
@Mapper
public interface ChessboardMapMapper extends BaseMapper<ChessboardMapDO> {
    /**
     * 查询棋盘地图
     *
     * @param id 棋盘地图主键
     * @return 棋盘地图
     */
    ChessboardMapVO selectChessboardMapVoById(Long id);

    /**
     * 分页查询棋盘地图
     *
     * @param dto 棋盘地图 dto
     * @return 棋盘地图集合
     */
    IPage<ChessboardMapVO> page(@Param("page") IPage<ChessboardMapVO> page,
                                @Param("dto") ChessboardMapDTO dto);

    default List<ChessboardMapDO> listAll() {
        return selectList(new LambdaQueryWrapper<ChessboardMapDO>()
                .select(ChessboardMapDO::getId, ChessboardMapDO::getTitle, ChessboardMapDO::getMapType)
        );
    }
}
