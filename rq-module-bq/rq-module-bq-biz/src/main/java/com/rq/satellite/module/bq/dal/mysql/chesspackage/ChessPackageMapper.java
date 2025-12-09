package com.rq.satellite.module.bq.dal.mysql.chesspackage;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackagePageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chesspackage.ChessPackageDO;
import com.rq.satellite.module.bq.enums.EnableStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 棋子包 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface ChessPackageMapper extends BaseMapperX<ChessPackageDO> {

    default PageResult<ChessPackageDO> selectPage(ChessPackagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ChessPackageDO>()
                .likeIfPresent(ChessPackageDO::getName, reqVO.getName())
                .eqIfPresent(ChessPackageDO::getDescription, reqVO.getDescription())
                .eqIfPresent(ChessPackageDO::getMapType, reqVO.getMapType())
                .eqIfPresent(ChessPackageDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ChessPackageDO::getVer, reqVO.getVer())
                .betweenIfPresent(ChessPackageDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ChessPackageDO::getId));
    }

    default List<ChessPackageDO> listAll(String type) {
        return selectList(new LambdaQueryWrapperX<ChessPackageDO>()
                .select(ChessPackageDO::getId, ChessPackageDO::getName, ChessPackageDO::getMapType)
                .eq(ChessPackageDO::getStatus, EnableStatusEnum.ENABLE.getValue())
                .eq(type != null, ChessPackageDO::getMapType, type)
        );
    }
}