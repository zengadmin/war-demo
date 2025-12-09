package com.rq.satellite.module.bq.controller.admin.chesstemplate.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 棋子模板新增/修改 Request VO")
@Data
public class ChessTemplateSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "15546")
    private Long id;

    @Schema(description = "模型code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "模型code不能为空")
    private String modelCode;

    @Schema(description = "棋子名", requiredMode = Schema.RequiredMode.REQUIRED, example = "棋子名")
    private String name;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    private String mapType;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    @Schema(description = "棋盘模板表单属性", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "棋盘模板表单属性不能为空")
    private Map<String,Object> attributes;

}