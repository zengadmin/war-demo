package com.rq.satellite.module.bq.dal.mysql.chess;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessPageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chess.ChessDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 棋子 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface ChessMapper extends BaseMapperX<ChessDO> {

    default PageResult<ChessDO> selectPage(ChessPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ChessDO>()
                .eqIfPresent(ChessDO::getModelCode, reqVO.getModelCode())
                .likeIfPresent(ChessDO::getName, reqVO.getName())
                .eqIfPresent(ChessDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ChessDO::getCampCode, reqVO.getCampCode())
                .eqIfPresent(ChessDO::getVer, reqVO.getVer())
                .betweenIfPresent(ChessDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ChessDO::getId));
    }

    default List<ChessDO> selectList(ChessPageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<ChessDO>()
                .eqIfPresent(ChessDO::getModelCode, reqVO.getModelCode())
                .likeIfPresent(ChessDO::getName, reqVO.getName())
                .eqIfPresent(ChessDO::getVer, reqVO.getVer())
                .betweenIfPresent(ChessDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ChessDO::getId));
    }

}