package com.rq.satellite.module.bq.controller.admin.processfsfile;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFileRespVO;
import com.rq.satellite.module.bq.dal.dataobject.processfsfile.ProcessFsFileDO;
import com.rq.satellite.module.bq.service.processfsfile.ProcessFsFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

import static com.rq.satellite.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 进程fs文件")
@RestController
@RequestMapping("/bq/process-fs-file")
@Validated
public class ProcessFsFileController {

    @Resource
    private ProcessFsFileService processFsFileService;

    @GetMapping("/get-file-info")
    @Operation(summary = "获得进程fs文件列表")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:scenario-fs-file:query')")
    public CommonResult<ProcessFsFileRespVO> getFileInfoByProcessId(@RequestParam("processId") Long processId) {
        return success(processFsFileService.getFileInfoByProcessId(processId));
    }

    @GetMapping("/get-data")
    @Operation(summary = "获得进程fs文件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:scenario-fs-file:query')")
    public CommonResult<Map<String,Double>> getScenarioFsFileData(@RequestParam("id") Long id) {
        ProcessFsFileDO processFsFile = processFsFileService.getProcessFsFile(id);
        return success(processFsFile.getFsData());
    }


    @GetMapping("/get-his-data")
    @Operation(summary = "获得进程fs文件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:scenario-fs-file:query')")
    public CommonResult<Map<String,Double>> getFsFileData(@RequestParam("processId") Long processId,
                                                          @RequestParam("mapType")String mapType,
                                                          @RequestParam("roundNumber") Integer roundNumber) {
        ProcessFsFileDO processFsFile = processFsFileService.getHisProcessFsFile(processId,mapType,roundNumber);
        if(processFsFile == null){
            return success(null);
        }
        return success(processFsFile.getFsData());
    }
}