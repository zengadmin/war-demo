package com.rq.satellite.module.bq.controller.admin.chesstemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 棋子模板 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ChessTemplateRespVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15546")
    @ExcelProperty("id")
    private Long id;

    @Schema(description = "模型id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模型id")
    private String modelCode;

    @Schema(description = "棋子名", requiredMode = Schema.RequiredMode.REQUIRED, example = "棋子名")
    @ExcelProperty("棋子名")
    private String name;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    @ExcelProperty("地图类型 zy zs")
    private String mapType;

    @Schema(description = "国家id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer countryId;

    @Schema(description = "国家", requiredMode = Schema.RequiredMode.REQUIRED, example = "国家名")
    private String countryName;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;


    @Schema(description = "棋盘模板表单属性", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String,Object> attributes;

}