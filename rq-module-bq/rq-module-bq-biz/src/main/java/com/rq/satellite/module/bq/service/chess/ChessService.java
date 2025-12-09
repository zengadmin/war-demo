package com.rq.satellite.module.bq.service.chess;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessRespVO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chess.ChessDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 棋子 Service 接口
 *
 * @author 睿淇科技
 */
public interface ChessService {

    /**
     * 创建棋子
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createChess(@Valid ChessSaveReqVO createReqVO);

    /**
     * 更新棋子
     *
     * @param updateReqVO 更新信息
     */
    void updateChess(@Valid ChessSaveReqVO updateReqVO);


    /**
     * 更新棋子模板
     *
     * @param updateReqVO
     */
    void updateChessTemplate(@Valid ChessSaveReqVO updateReqVO);

    /**
     * 删除棋子
     *
     * @param id 编号
     */
    void deleteChess(Long id);

    /**
     * 获得棋子
     *
     * @param id 编号
     * @return 棋子
     */
    ChessRespVO getChess(Long id);

    /**
     * 获得棋子分页
     *
     * @param pageReqVO 分页查询
     * @return 棋子分页
     */
    PageResult<ChessRespVO> getChessPage(ChessPageReqVO pageReqVO);

    /**
     * 获得棋子列表
     *
     * @param pageReqVO
     * @return:
     */
    List<ChessDO> getChessList(ChessPageReqVO pageReqVO);

}