package com.rq.satellite.module.bq.controller.admin.scenario;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFilePageReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFileRespVO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioFsFileDO;
import com.rq.satellite.module.bq.service.scenario.ScenarioFsFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Map;

import static com.rq.satellite.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 想定fs文件")
@RestController
@RequestMapping("/bq/scenario-fs-file")
@Validated
public class ScenarioFsFileController {

    @Resource
    private ScenarioFsFileService scenarioFsFileService;

    @GetMapping("/get")
    @Operation(summary = "获得想定fs文件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:scenario-fs-file:query')")
    public CommonResult<ScenarioFsFileRespVO> getScenarioFsFile(@RequestParam("id") Long id) {
        ScenarioFsFileDO scenarioFsFile = scenarioFsFileService.getScenarioFsFile(id);
        return success(BeanUtils.toBean(scenarioFsFile, ScenarioFsFileRespVO.class));
    }

    @GetMapping("/get-file-info")
    @Operation(summary = "获得想定fs文件列表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:scenario-fs-file:query')")
    public CommonResult<ScenarioFsFileRespVO> getFileInfoByZipMd5(@RequestParam("scenarioId") Long scenarioId) {
        return success(scenarioFsFileService.getFileInfoByScenarioId(scenarioId));
    }

    @GetMapping("/get-data")
    @Operation(summary = "获得想定fs文件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:scenario-fs-file:query')")
    public CommonResult<Map<String,Double>> getScenarioFsFileData(@RequestParam("id") Long id) {
        ScenarioFsFileDO scenarioFsFile = scenarioFsFileService.getScenarioFsFile(id);
        return success(scenarioFsFile.getFsData());
    }

    @GetMapping("/page")
    @Operation(summary = "获得想定fs文件分页")
   // @PreAuthorize("@ss.hasPermission('bq:scenario-fs-file:query')")
    public CommonResult<PageResult<ScenarioFsFileRespVO>> getScenarioFsFilePage(@Valid ScenarioFsFilePageReqVO pageReqVO) {
        PageResult<ScenarioFsFileDO> pageResult = scenarioFsFileService.getScenarioFsFilePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ScenarioFsFileRespVO.class));
    }



}