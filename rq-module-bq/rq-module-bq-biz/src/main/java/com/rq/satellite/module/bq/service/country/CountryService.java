package com.rq.satellite.module.bq.service.country;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountryPageReqVO;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountrySaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.country.CountryDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 元数据国家 Service 接口
 *
 * @author 睿淇科技
 */
public interface CountryService {

    /**
     * 创建元数据国家
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Integer createCountry(@Valid CountrySaveReqVO createReqVO);

    /**
     * 更新元数据国家
     *
     * @param updateReqVO 更新信息
     */
    void updateCountry(@Valid CountrySaveReqVO updateReqVO);

    /**
     * 删除元数据国家
     *
     * @param id 编号
     */
    void deleteCountry(Integer id);

    /**
     * 获得元数据国家
     *
     * @param id 编号
     * @return 元数据国家
     */
    CountryDO getCountry(Integer id);

    /**
     * 获得元数据国家分页
     *
     * @param pageReqVO 分页查询
     * @return 元数据国家分页
     */
    PageResult<CountryDO> getCountryPage(CountryPageReqVO pageReqVO);

    /**
     * 获得元数据国家列表
     *
     * @param pageReqVO
     * @return:
     */
    List<CountryDO> getCountryList(CountryPageReqVO pageReqVO);

}