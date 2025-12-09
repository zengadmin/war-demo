package com.rq.satellite.module.bq.dal.mysql.chessorganize;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizePageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chessorganize.ChessOrganizeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 棋子编程 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface ChessOrganizeMapper extends BaseMapperX<ChessOrganizeDO> {

    default PageResult<ChessOrganizeDO> selectPage(ChessOrganizePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ChessOrganizeDO>()
                .eqIfPresent(ChessOrganizeDO::getCountryId, reqVO.getCountryId())
                .likeIfPresent(ChessOrganizeDO::getCountryName, reqVO.getCountryName())
                .likeIfPresent(ChessOrganizeDO::getName, reqVO.getName())
                .eqIfPresent(ChessOrganizeDO::getChessOrganizeType, reqVO.getChessOrganizeType())
                .eqIfPresent(ChessOrganizeDO::getDescription, reqVO.getDescription())
                .eqIfPresent(ChessOrganizeDO::getOrganizeStatus, reqVO.getOrganizeStatus())
                .eqIfPresent(ChessOrganizeDO::getSystemVersion, reqVO.getSystemVersion())
                .eqIfPresent(ChessOrganizeDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ChessOrganizeDO::getCampCode, reqVO.getCampCode())
                .eqIfPresent(ChessOrganizeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ChessOrganizeDO::getVer, reqVO.getVer())
                .betweenIfPresent(ChessOrganizeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ChessOrganizeDO::getId));
    }

    default List<ChessOrganizeDO> selectList(ChessOrganizePageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<ChessOrganizeDO>()
                .likeIfPresent(ChessOrganizeDO::getName, reqVO.getName())
                .eqIfPresent(ChessOrganizeDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ChessOrganizeDO::getChessOrganizeType, reqVO.getChessOrganizeType())
                .eqIfPresent(ChessOrganizeDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ChessOrganizeDO::getCampCode, reqVO.getCampCode())
                .orderByDesc(ChessOrganizeDO::getId)
        );
    }

}