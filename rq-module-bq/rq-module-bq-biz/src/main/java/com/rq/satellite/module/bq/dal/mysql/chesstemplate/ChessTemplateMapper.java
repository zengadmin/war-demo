package com.rq.satellite.module.bq.dal.mysql.chesstemplate;

import java.util.*;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplate.ChessTemplateDO;
import org.apache.ibatis.annotations.Mapper;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.*;

/**
 * 棋子模板 Mapper
 *
 * @author admin
 */
@Mapper
public interface ChessTemplateMapper extends BaseMapperX<ChessTemplateDO> {

    default PageResult<ChessTemplateDO> selectPage(ChessTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ChessTemplateDO>()
                .eqIfPresent(ChessTemplateDO::getModelCode, reqVO.getModelCode())
                .likeIfPresent(ChessTemplateDO::getName, reqVO.getName())
                .eqIfPresent(ChessTemplateDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ChessTemplateDO::getMapType, reqVO.getMapType())
                .orderByDesc(ChessTemplateDO::getId));
    }

    List<ChessTemplateRespVO> getSimpleChessTemplate(ChessTemplateRespVO req);
}