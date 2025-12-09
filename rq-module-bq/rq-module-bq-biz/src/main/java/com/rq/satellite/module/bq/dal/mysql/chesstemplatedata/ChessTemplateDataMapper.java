package com.rq.satellite.module.bq.dal.mysql.chesstemplatedata;

import java.util.*;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplatedata.ChessTemplateDataDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 棋子模板数据 Mapper
 *
 * @author admin
 */
@Mapper
public interface ChessTemplateDataMapper extends BaseMapperX<ChessTemplateDataDO> {

    default void updateByInstanceIdAndAttributeCode(ChessTemplateDataDO jsonDataAttr) {
        update(jsonDataAttr, new LambdaQueryWrapperX<ChessTemplateDataDO>()
                .eq(ChessTemplateDataDO::getInstanceId, jsonDataAttr.getInstanceId())
                .eq(ChessTemplateDataDO::getAttributeCode, jsonDataAttr.getAttributeCode()));
    }

    default ChessTemplateDataDO selectByInstanceIdAndAttributeCode(Long instanceId, String attributeCode) {
        return selectOne(new LambdaQueryWrapperX<ChessTemplateDataDO>()
                .eq(ChessTemplateDataDO::getInstanceId, instanceId)
                .eq(ChessTemplateDataDO::getAttributeCode, attributeCode));
    }


    default List<ChessTemplateDataDO> selectByInstanceId(Long instanceId) {
        return selectList(new LambdaQueryWrapperX<ChessTemplateDataDO>()
                .eq(ChessTemplateDataDO::getInstanceId, instanceId));
    }

}