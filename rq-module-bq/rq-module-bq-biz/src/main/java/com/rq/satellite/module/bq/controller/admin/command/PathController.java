package com.rq.satellite.module.bq.controller.admin.command;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.PathVO;
import com.rq.satellite.module.bq.service.deduce.service.PathService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "推演 - 路径规划")
@RestController("pathController")
@RequestMapping("/deduce/path")
public class PathController {
    @Resource
    private PathService pathService;

    @PostMapping("/findPath")
    @Operation(summary = "路径规划")
    public CommonResult<PathVO> findPath(@RequestBody MoveParamVO moveParamVO) {
        PathVO pathVO = pathService.findPath(moveParamVO);
        return CommonResult.success(pathVO);
    }


    @PostMapping("/findSimplePath")
    @Operation(summary = "简单的路径规划")
    public CommonResult<List<String>> findSimplePath(@RequestBody MoveParamVO moveParamVO) {
        List<String> pathVO = pathService.findSimplePath(moveParamVO);
        return CommonResult.success(pathVO);
    }
}
