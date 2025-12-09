package com.rq.satellite.module.bq.dal.mysql.chessorganize;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeRelationPageReqVO;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeRelationTreeVO;
import com.rq.satellite.module.bq.dal.dataobject.chessorganize.ChessOrganizeRelationDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 棋子编程关联 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface ChessOrganizeRelationMapper extends BaseMapperX<ChessOrganizeRelationDO> {

    default PageResult<ChessOrganizeRelationDO> selectPage(ChessOrganizeRelationPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ChessOrganizeRelationDO>()
                .eqIfPresent(ChessOrganizeRelationDO::getChessOrganizeId, reqVO.getChessOrganizeId())
                .eqIfPresent(ChessOrganizeRelationDO::getType, reqVO.getType())
                .eqIfPresent(ChessOrganizeRelationDO::getParentId, reqVO.getParentId())
                .eqIfPresent(ChessOrganizeRelationDO::getChessId, reqVO.getChessId())
                .eqIfPresent(ChessOrganizeRelationDO::getAttachChessId, reqVO.getAttachChessId())
                .eqIfPresent(ChessOrganizeRelationDO::getCountryId, reqVO.getCountryId())
                .eqIfPresent(ChessOrganizeRelationDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ChessOrganizeRelationDO::getVer, reqVO.getVer())
                .betweenIfPresent(ChessOrganizeRelationDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ChessOrganizeRelationDO::getId));
    }

    void deleteByChessOrganizeId(@Param("chessOrganizeId") Long chessOrganizeId);

    List<ChessOrganizeRelationTreeVO> listExtra(Long chessOrganizeId);

    default List<ChessOrganizeRelationDO> selectListByChessOrganizeId(Long chessOrganizeId) {
        return selectList(new LambdaQueryWrapperX<ChessOrganizeRelationDO>()
                .eq(ChessOrganizeRelationDO::getChessOrganizeId, chessOrganizeId));
    }
}