package com.rq.satellite.module.bq.dal.mysql.country;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountryPageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.country.CountryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 元数据国家 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface CountryMapper extends BaseMapperX<CountryDO> {

    default PageResult<CountryDO> selectPage(CountryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CountryDO>()
                .likeIfPresent(CountryDO::getName, reqVO.getName())
                .eqIfPresent(CountryDO::getCode, reqVO.getCode())
                .likeIfPresent(CountryDO::getShowName, reqVO.getShowName())
                .eqIfPresent(CountryDO::getShowColor, reqVO.getShowColor())
                .eqIfPresent(CountryDO::getSummary, reqVO.getSummary())
                .eqIfPresent(CountryDO::getAttachmentId1, reqVO.getAttachmentId1())
                .eqIfPresent(CountryDO::getAttachmentId2, reqVO.getAttachmentId2())
                .eqIfPresent(CountryDO::getEfficiency, reqVO.getEfficiency())
                .eqIfPresent(CountryDO::getInitialize, reqVO.getInitialize())
                .eqIfPresent(CountryDO::getStatus, reqVO.getStatus())
                .orderByDesc(CountryDO::getId));
    }

    default List<CountryDO> selectList(CountryPageReqVO reqVO) {
        return selectList(new LambdaQueryWrapperX<CountryDO>()
                .likeIfPresent(CountryDO::getName, reqVO.getName())
                .eqIfPresent(CountryDO::getCode, reqVO.getCode())
                .likeIfPresent(CountryDO::getShowName, reqVO.getShowName())
                .eqIfPresent(CountryDO::getShowColor, reqVO.getShowColor())
                .eqIfPresent(CountryDO::getSummary, reqVO.getSummary())
        );
    }

}