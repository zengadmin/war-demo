package com.rq.satellite.module.bq.controller.admin.chesspackage.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 棋子包 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ChessPackageRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "红方棋子编成id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    private Long redOrganizeId;

    @Schema(description = "蓝方棋子编成id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    private Long blueOrganizeId;

    @Schema(description = "红方图外棋子编成 id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    private Long redOutOrganizeId;

    @Schema(description = "蓝方图外棋子编成 id", requiredMode = Schema.RequiredMode.REQUIRED, example = "5592")
    private Long blueOutOrganizeId;

    @Schema(description = "棋子包名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("棋子包名称")
    private String name;

    @Schema(description = "详情", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    @ExcelProperty("详情")
    private String description;

    @Schema(description = "类型：zs：战术、zy：战役", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("类型：zs：战术、zy：战役")
    private String mapType;

    @Schema(description = "状态", example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "数据版本")
    @ExcelProperty("数据版本")
    private Integer ver;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "棋子编程数据")
    @ExcelProperty("棋子编程数据")
    private List<ChessOrganizeRespVO> chessOrganizeRespVOS;

}