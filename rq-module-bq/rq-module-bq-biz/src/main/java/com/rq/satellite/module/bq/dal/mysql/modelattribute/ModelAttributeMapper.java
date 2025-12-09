package com.rq.satellite.module.bq.dal.mysql.modelattribute;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.ModelAttributePageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.modelattribute.ModelAttributeDO;
import com.rq.satellite.module.bq.enums.EnableStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 模型属性 Mapper
 *
 * @author admin
 */
@Mapper
public interface ModelAttributeMapper extends BaseMapperX<ModelAttributeDO> {

    default PageResult<ModelAttributeDO> selectPage(ModelAttributePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ModelAttributeDO>()
                .eqIfPresent(ModelAttributeDO::getModelCode, reqVO.getModelCode())
                .likeIfPresent(ModelAttributeDO::getName, reqVO.getName())
                .eqIfPresent(ModelAttributeDO::getCode, reqVO.getCode())
                .eqIfPresent(ModelAttributeDO::getParentCode, reqVO.getParentCode())
                .eqIfPresent(ModelAttributeDO::getUiType, reqVO.getUiType())
                .eqIfPresent(ModelAttributeDO::getDbType, reqVO.getDbType())
                .eqIfPresent(ModelAttributeDO::getSourceType, reqVO.getSourceType())
                .eqIfPresent(ModelAttributeDO::getSourceExtend, reqVO.getSourceExtend())
                .eqIfPresent(ModelAttributeDO::getIsArr, reqVO.getIsArr())
                .eqIfPresent(ModelAttributeDO::getNotNullable, reqVO.getNotNullable())
                .eqIfPresent(ModelAttributeDO::getCascadeCode, reqVO.getCascadeCode())
                .eqIfPresent(ModelAttributeDO::getCascadeParam, reqVO.getCascadeParam())
                .eqIfPresent(ModelAttributeDO::getIsSearch, reqVO.getIsSearch())
                .eqIfPresent(ModelAttributeDO::getDescription, reqVO.getDescription())
                .eqIfPresent(ModelAttributeDO::getGroupId, reqVO.getGroupId())
                .eqIfPresent(ModelAttributeDO::getDefaultValue, reqVO.getDefaultValue())
                .eqIfPresent(ModelAttributeDO::getModifiable, reqVO.getModifiable())
                .eqIfPresent(ModelAttributeDO::getStep, reqVO.getStep())
                .eqIfPresent(ModelAttributeDO::getHide, reqVO.getHide())
                .eqIfPresent(ModelAttributeDO::getMin, reqVO.getMin())
                .eqIfPresent(ModelAttributeDO::getMax, reqVO.getMax())
                .eqIfPresent(ModelAttributeDO::getUnit, reqVO.getUnit())
                .eqIfPresent(ModelAttributeDO::getSort, reqVO.getSort())
                .eqIfPresent(ModelAttributeDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ModelAttributeDO::getVer, reqVO.getVer())
                .betweenIfPresent(ModelAttributeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ModelAttributeDO::getId));
    }

    default List<ModelAttributeDO> getAttributeByModelCode(String modelCode) {
        return selectList(new LambdaQueryWrapperX<ModelAttributeDO>()
                .eq(ModelAttributeDO::getModelCode, modelCode)
                .eq(ModelAttributeDO::getStatus, EnableStatusEnum.ENABLE.getValue())
                .orderByAsc(ModelAttributeDO::getGroupId,ModelAttributeDO::getSort)
        );
    }
}