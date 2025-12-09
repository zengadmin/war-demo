package com.rq.satellite.module.bq.dal.mysql.model;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.model.vo.ModelPageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.model.ModelDO;
import com.rq.satellite.module.bq.enums.EnableStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 模型信息 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface ModelMapper extends BaseMapperX<ModelDO> {

    default PageResult<ModelDO> selectPage(ModelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ModelDO>()
                .likeIfPresent(ModelDO::getName, reqVO.getName())
                .eqIfPresent(ModelDO::getCode, reqVO.getCode())
                .eqIfPresent(ModelDO::getCategory, reqVO.getCategory())
                .eqIfPresent(ModelDO::getParentCode, reqVO.getParentCode())
                .eqIfPresent(ModelDO::getDescription, reqVO.getDescription())
                .eqIfPresent(ModelDO::getAlone, reqVO.getAlone())
                .eqIfPresent(ModelDO::getModelTable, reqVO.getModelTable())
                .eqIfPresent(ModelDO::getAttributeTable, reqVO.getAttributeTable())
                .eqIfPresent(ModelDO::getInitialize, reqVO.getInitialize())
                .eqIfPresent(ModelDO::getSort, reqVO.getSort())
                .eqIfPresent(ModelDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ModelDO::getVer, reqVO.getVer())
                .betweenIfPresent(ModelDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ModelDO::getId));
    }

    default List<ModelDO> getModelByCategory(String category) {
        return selectList(new LambdaQueryWrapperX<ModelDO>()
                .eq(ModelDO::getCategory, category)
                .eq(ModelDO::getStatus, EnableStatusEnum.ENABLE.getValue())
                .orderByAsc(ModelDO::getSort)
        );
    }
}