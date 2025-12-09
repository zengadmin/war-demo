package com.rq.satellite.module.bq.service.chessorganize;

import cn.hutool.core.lang.tree.Tree;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chessorganize.ChessOrganizeDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 棋子编程 Service 接口
 *
 * @author 睿淇科技
 */
public interface ChessOrganizeService {

    /**
     * 创建棋子编程
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createChessOrganize(@Valid ChessOrganizeSaveReqVO createReqVO);

    /**
     * 更新棋子编程
     *
     * @param updateReqVO 更新信息
     */
    void updateChessOrganize(@Valid ChessOrganizeSaveReqVO updateReqVO);

    /**
     * 删除棋子编程
     *
     * @param id 编号
     */
    void deleteChessOrganize(Long id);

    /**
     * 获得棋子编程
     *
     * @param id 编号
     * @return 棋子编程
     */
    ChessOrganizeDO getChessOrganize(Long id);

    /**
     * 获得棋子编程分页
     *
     * @param pageReqVO 分页查询
     * @return 棋子编程分页
     */
    PageResult<ChessOrganizeDO> getChessOrganizePage(ChessOrganizePageReqVO pageReqVO);

    /**
     * 获得棋子编成列表
     *
     * @param pageReqVO
     * @return:
     */
    List<ChessOrganizeDO> getChessOrganizeList(ChessOrganizePageReqVO pageReqVO);

    /**
     * 获得棋子编成树结构
     *
     * @return 树结构
     */
    List<Tree<String>> getChessOrganizeTree(Long chessOrganizeId);

    /**
     * 获得棋子编成树结构-包含棋子属性
     *
     * @return 树结构
     */
    List<Tree<String>> getChessOrganizeTreeExtra(Long chessOrganizeId);

}