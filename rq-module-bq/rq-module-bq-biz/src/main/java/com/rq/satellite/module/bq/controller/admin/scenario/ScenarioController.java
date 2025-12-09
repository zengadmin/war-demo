package com.rq.satellite.module.bq.controller.admin.scenario;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.ScenarioPageReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.ScenarioRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.ScenarioSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.seat.ScenarioSeatRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.seat.ScenarioSeatSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioSeatDO;
import com.rq.satellite.module.bq.service.scenario.ScenarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static com.rq.satellite.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 想定")
@RestController
@RequestMapping("/bq/scenario")
@Validated
public class ScenarioController {

    @Resource
    private ScenarioService scenarioService;

    @PostMapping("/create")
    @Operation(summary = "创建想定")
    @PreAuthorize("@ss.hasPermission('bq:scenario:create')")
    public CommonResult<Long> createScenario(@Valid @RequestBody ScenarioSaveReqVO createReqVO) {
        return success(scenarioService.createScenario(createReqVO));
    }

    @PostMapping("/copy")
    @Operation(summary = "复制想定")
    @PreAuthorize("@ss.hasPermission('bq:scenario:create')")
    public CommonResult<Long> copyScenario( @RequestBody ScenarioSaveReqVO createReqVO) {
        return success(scenarioService.copyScenario(createReqVO));
    }


    @PostMapping("/publish")
    @Operation(summary = "发布想定")
    @PreAuthorize("@ss.hasPermission('bq:scenario:create')")
    public CommonResult<Long> publishScenario(@RequestBody ScenarioSaveReqVO createReqVO) {
        scenarioService.publishScenario(createReqVO);
        return success();
    }


    @PutMapping("/update")
    @Operation(summary = "更新想定")
    @PreAuthorize("@ss.hasPermission('bq:scenario:update')")
    public CommonResult<Long> updateScenario(@Valid @RequestBody ScenarioSaveReqVO updateReqVO) {
        scenarioService.updateScenario(updateReqVO);
        return success(updateReqVO.getId());
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除想定")
    @Parameter(name = "id", description = "编号", required = true)
    //@PreAuthorize("@ss.hasPermission('bq:scenario:delete')")
    public CommonResult<Boolean> deleteScenario(@RequestParam("id") Long id) {
        scenarioService.deleteScenario(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得想定")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    //@PreAuthorize("@ss.hasPermission('bq:scenario:query')")
    public CommonResult<ScenarioRespVO> getScenario(@RequestParam("id") Long id) {
        ScenarioRespVO scenario = scenarioService.getScenario(id);
        return success(scenario);
    }

    @GetMapping("/page")
    @Operation(summary = "获得想定分页")
    // @PreAuthorize("@ss.hasPermission('bq:scenario:query')")
    public CommonResult<PageResult<ScenarioRespVO>> getScenarioPage(@Valid ScenarioPageReqVO pageReqVO) {
        PageResult<ScenarioRespVO> pageResult = scenarioService.getScenarioPage(pageReqVO);
        return success(pageResult);
    }

    @GetMapping("/seat")
    @Operation(summary = "获得想定座位")
    public CommonResult<List<ScenarioSeatRespVO>> getScenarioSeat(@Valid ScenarioSeatSaveReqVO saveReqVO) {
        List<ScenarioSeatDO> list = scenarioService.getScenarioSeat(saveReqVO.getScenarioId(), saveReqVO.getMapType());
        return success(BeanUtils.toBean(list, ScenarioSeatRespVO.class));
    }


}