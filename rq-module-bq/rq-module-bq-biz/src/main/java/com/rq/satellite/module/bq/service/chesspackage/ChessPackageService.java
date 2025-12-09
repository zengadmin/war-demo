package com.rq.satellite.module.bq.service.chesspackage;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackagePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackageRespVO;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackageSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chesspackage.ChessPackageDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 棋子包 Service 接口
 *
 * @author 睿淇科技
 */
public interface ChessPackageService {

    /**
     * 创建棋子包
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createChessPackage(@Valid ChessPackageSaveReqVO createReqVO);

    /**
     * 更新棋子包
     *
     * @param updateReqVO 更新信息
     */
    void updateChessPackage(@Valid ChessPackageSaveReqVO updateReqVO);

    /**
     * 删除棋子包
     *
     * @param id 编号
     */
    void deleteChessPackage(Long id);

    /**
     * 获得棋子包
     *
     * @param id 编号
     * @return 棋子包
     */
    ChessPackageRespVO getChessPackage(Long id);

    /**
     * 获得棋子包分页
     *
     * @param pageReqVO 分页查询
     * @return 棋子包分页
     */
    PageResult<ChessPackageDO> getChessPackagePage(ChessPackagePageReqVO pageReqVO);

    /**
     * 获取所有棋子包(查询的字段不全，如有需要请自行添加)
     */
    List<ChessPackageDO> listAll(String type);
}