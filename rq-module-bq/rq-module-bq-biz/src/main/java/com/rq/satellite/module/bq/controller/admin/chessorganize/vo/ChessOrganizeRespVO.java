package com.rq.satellite.module.bq.controller.admin.chessorganize.vo;

import cn.hutool.core.lang.tree.Tree;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 棋子编程 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ChessOrganizeRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23888")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "类型", example = "zs")
    @ExcelProperty("类型")
    private String mapType;

    @Schema(description = "阵营", example = "红方")
    @ExcelProperty("阵营")
    private String campCode;

    @Schema(description = "所属国家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24256")
    @ExcelProperty("所属国家ID")
    private Integer countryId;

    @Schema(description = "国家名称", example = "张三")
    @ExcelProperty("国家名称")
    private String countryName;

    @Schema(description = "编程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("编程名称")
    private String name;

    @Schema(description = "棋子编程类型（1：普通棋子 2：图外棋子）", example = "1")
    @ExcelProperty("棋子编程类型")
    private Integer chessOrganizeType;

    @Schema(description = "详情", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    @ExcelProperty("详情")
    private String description;

    @Schema(description = "棋子编成", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    private List<Tree<String>> chessOrganize;


}