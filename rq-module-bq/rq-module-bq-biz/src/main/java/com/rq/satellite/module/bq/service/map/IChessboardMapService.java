package com.rq.satellite.module.bq.service.map;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.map.dto.ChessboardMapDTO;
import com.rq.satellite.module.bq.controller.admin.map.vo.ChessboardMapVO;

import java.util.List;
import java.util.Map;


/**
 * 棋盘地图Service接口
 *
 * @author admin
 * @date 2025-09-16
 */
public interface IChessboardMapService {
    /**
     * 查询棋盘地图
     *
     * @param id 棋盘地图主键
     * @return 棋盘地图
     */
    ChessboardMapVO selectChessboardMapById(Long id);

    /**
     * 查询棋盘地图分页列表
     *
     * @param chessboardMap 棋盘地图
     * @return 棋盘地图集合
     */
    PageResult<ChessboardMapVO> selectChessboardMapPage(ChessboardMapDTO chessboardMap);

    /**
     * 新增棋盘地图
     *
     * @param chessboardMap 棋盘地图
     * @return 结果
     */
    int insertChessboardMap(ChessboardMapDTO chessboardMap);

    /**
     * 修改棋盘地图
     *
     * @param chessboardMap 棋盘地图
     * @return 结果
     */
    int updateChessboardMap(ChessboardMapDTO chessboardMap);

    /**
     * 删除棋盘地图信息
     *
     * @param id 棋盘地图主键
     * @return 结果
     */
    int deleteChessboardMapById(Long id);

    /**
     * 查询所有棋盘地图(字段查询不全，如有需要自行添加下)
     *
     * @return 棋盘地图集合
     */
    List<ChessboardMapVO> listAll();

    /**
     * 获取地图六角格属性
     *
     * @param mapId
     * @return:
     */
    Map<String, Map<String, Object>> getMapDetail(Long mapId);

    /**
     * 获取地图六角格属性
     *
     * @param mapId
     * @param hexId
     * @return:
     */
    Map<String, Object> getMapItem(Long mapId, String hexId);
}
