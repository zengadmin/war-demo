package com.rq.satellite.module.bq.controller.admin.chess.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import javax.validation.constraints.*;

@Schema(description = "管理后台 - 棋子新增/修改 Request VO")
@Data
public class ChessSaveReqVO {

    @Schema(description = "[Id]", requiredMode = Schema.RequiredMode.REQUIRED, example = "2277")
    private Long id;

    @Schema(description = "棋子名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    private String name;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    private String mapType;

    @Schema(description = "阵营", requiredMode = Schema.RequiredMode.REQUIRED, example = "红方")
    private String campCode;

    @Schema(description = "国家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer countryId;

    @Schema(description = "棋子描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "棋子描述")
    private String remark;

    @Schema(description = "棋子模板ID")
    private Long chessTemplateId;

    @Schema(description = "棋盘模板表单属性", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String,Object> attributes;

}