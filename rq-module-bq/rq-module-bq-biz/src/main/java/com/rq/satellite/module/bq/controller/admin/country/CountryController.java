package com.rq.satellite.module.bq.controller.admin.country;

import com.rq.satellite.framework.apilog.core.annotation.ApiAccessLog;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.excel.core.util.ExcelUtils;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountryPageReqVO;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountryRespVO;
import com.rq.satellite.module.bq.controller.admin.country.vo.CountrySaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.country.CountryDO;
import com.rq.satellite.module.bq.service.country.CountryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

import static com.rq.satellite.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.rq.satellite.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 元数据国家")
@RestController
@RequestMapping("/meta/country")
@Validated
public class CountryController {

    @Resource
    private CountryService countryService;

    @PostMapping("/create")
    @Operation(summary = "创建元数据国家")
    //@PreAuthorize("@ss.hasPermission('meta:country:create')")
    public CommonResult<Integer> createCountry(@Valid @RequestBody CountrySaveReqVO createReqVO) {
        return success(countryService.createCountry(createReqVO));
    }

    @PutMapping("/update")
    //@Operation(summary = "更新元数据国家")
    @PreAuthorize("@ss.hasPermission('meta:country:update')")
    public CommonResult<Boolean> updateCountry(@Valid @RequestBody CountrySaveReqVO updateReqVO) {
        countryService.updateCountry(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除元数据国家")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('meta:country:delete')")
    public CommonResult<Boolean> deleteCountry(@RequestParam("id") Integer id) {
        countryService.deleteCountry(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得元数据国家")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('meta:country:query')")
    public CommonResult<CountryRespVO> getCountry(@RequestParam("id") Integer id) {
        CountryDO country = countryService.getCountry(id);
        return success(BeanUtils.toBean(country, CountryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得元数据国家分页")
    // @PreAuthorize("@ss.hasPermission('meta:country:query')")
    public CommonResult<PageResult<CountryRespVO>> getCountryPage(@Valid CountryPageReqVO pageReqVO) {
        PageResult<CountryDO> pageResult = countryService.getCountryPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CountryRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得元数据国家列表")
    public CommonResult<List<CountryRespVO>> getCountryList(@Valid CountryPageReqVO pageReqVO) {
        List<CountryDO> pageResult = countryService.getCountryList(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CountryRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出元数据国家 Excel")
    //@PreAuthorize("@ss.hasPermission('meta:country:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCountryExcel(@Valid CountryPageReqVO pageReqVO,
                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CountryDO> list = countryService.getCountryPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "元数据国家.xls", "数据", CountryRespVO.class,
                BeanUtils.toBean(list, CountryRespVO.class));
    }

}