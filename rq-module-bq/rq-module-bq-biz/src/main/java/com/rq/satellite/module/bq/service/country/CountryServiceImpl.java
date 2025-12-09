package com.rq.satellite.module.bq.service.country;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountryPageReqVO;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountrySaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.country.CountryDO;
import com.rq.satellite.module.bq.dal.mysql.country.CountryMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.COUNTRY_NOT_EXISTS;


/**
 * 元数据国家 Service 实现类
 *
 * @author 睿淇科技
 */
@Service
@Validated
public class CountryServiceImpl implements CountryService {

    @Resource
    private CountryMapper countryMapper;

    @Override
    public Integer createCountry(CountrySaveReqVO createReqVO) {
        // 插入
        CountryDO country = BeanUtils.toBean(createReqVO, CountryDO.class);
        countryMapper.insert(country);
        // 返回
        return country.getId();
    }

    @Override
    public void updateCountry(CountrySaveReqVO updateReqVO) {
        // 校验存在
        validateCountryExists(updateReqVO.getId());
        // 更新
        CountryDO updateObj = BeanUtils.toBean(updateReqVO, CountryDO.class);
        countryMapper.updateById(updateObj);
    }

    @Override
    public void deleteCountry(Integer id) {
        // 校验存在
        validateCountryExists(id);
        // 删除
        countryMapper.deleteById(id);
    }

    private void validateCountryExists(Integer id) {
        if (countryMapper.selectById(id) == null) {
            throw exception(COUNTRY_NOT_EXISTS);
        }
    }

    @Override
    public CountryDO getCountry(Integer id) {
        return countryMapper.selectById(id);
    }

    @Override
    public PageResult<CountryDO> getCountryPage(CountryPageReqVO pageReqVO) {
        return countryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CountryDO> getCountryList(CountryPageReqVO pageReqVO) {
        return countryMapper.selectList(pageReqVO);
    }
}