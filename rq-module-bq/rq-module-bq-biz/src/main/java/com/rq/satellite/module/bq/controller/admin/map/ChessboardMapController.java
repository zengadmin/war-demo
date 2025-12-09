package com.rq.satellite.module.bq.controller.admin.map;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.map.dto.ChessboardMapDTO;
import com.rq.satellite.module.bq.controller.admin.map.vo.ChessboardMapVO;
import com.rq.satellite.module.bq.enums.ErrorCodeConstants;
import com.rq.satellite.module.bq.service.map.IChessboardMapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 棋盘地图Controller
 *
 * @author admin
 * @date 2025-09-16
 */

@Tag(name = "棋盘 - 地图")
@RestController
@RequestMapping("/chessboard/map")
public class ChessboardMapController {
    @Resource
    private IChessboardMapService chessboardMapService;

    /**
     * 查询棋盘地图列表
     */
//    @PreAuthorize("@ss.hasPermi('chessboard:map:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<ChessboardMapVO>> list(ChessboardMapDTO chessboardMap) {
        PageResult<ChessboardMapVO> page = chessboardMapService.selectChessboardMapPage(chessboardMap);
        return CommonResult.success(page);
    }

    @GetMapping("/list-all")
    public CommonResult<List<ChessboardMapVO>> listAll() {
        List<ChessboardMapVO> list = chessboardMapService.listAll();
        return CommonResult.success(list);
    }

    /**
     * 获取棋盘地图详细信息
     */
    @GetMapping(value = "/{id}")
    public CommonResult<ChessboardMapVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(chessboardMapService.selectChessboardMapById(id));
    }

    /**
     * 新增棋盘地图
     */
    @Operation(summary = "创建棋盘地图")
    @PostMapping
//    @PreAuthorize("@ss.hasPermission('chessboard:map:create')")
    public CommonResult<Void> add(@Validated(ChessboardMapDTO.Insert.class) @RequestBody ChessboardMapDTO chessboardMap) {
        return toResult(chessboardMapService.insertChessboardMap(chessboardMap));
    }

    /**
     * 修改棋盘地图
     */
    @PutMapping
    @Operation(summary = "更新棋盘地图")
//    @PreAuthorize("@ss.hasPermission('chessboard:map:update')")
    public CommonResult<Void> edit(@Validated(ChessboardMapDTO.Update.class) @RequestBody ChessboardMapDTO chessboardMap) {
        return toResult(chessboardMapService.updateChessboardMap(chessboardMap));
    }

    /**
     * 删除棋盘地图
     */
    @Operation(summary = "删除棋盘地图")
    @DeleteMapping("/{id}")
    @Parameter(name = "id", description = "编号", required = true)
//    @PreAuthorize("@ss.hasPermission('chessboard:map:delete')")
    public CommonResult<Void> remove(@PathVariable Long id) {
        return toResult(chessboardMapService.deleteChessboardMapById(id));
    }


    public static <T> CommonResult<T> toResult(int rows) {
        return rows > 0 ? CommonResult.success() : CommonResult.error(ErrorCodeConstants.OPERATION_ERROR);
    }
}
