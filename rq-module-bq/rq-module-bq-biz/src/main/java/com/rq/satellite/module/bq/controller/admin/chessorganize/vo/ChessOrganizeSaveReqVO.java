package com.rq.satellite.module.bq.controller.admin.chessorganize.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 棋子编程新增/修改 Request VO")
@Data
public class ChessOrganizeSaveReqVO {

    @Schema(description = "id", requiredMode = Schema.RequiredMode.REQUIRED, example = "23888")
    private Long id;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    private String mapType;

    @Schema(description = "阵营", requiredMode = Schema.RequiredMode.REQUIRED, example = "红方")
    private String campCode;

    @Schema(description = "所属国家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24256")
//    @NotNull(message = "所属国家ID不能为空")
    private Integer countryId;

    @Schema(description = "国家名称", example = "张三")
    private String countryName;

    @Schema(description = "编程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "编程名称不能为空")
    private String name;

    @Schema(description = "棋子编程类型（1：普通棋子 2：图外棋子）", example = "1")
    @NotNull(message = "棋子编程类型不能为空")
    private Integer chessOrganizeType;

    @Schema(description = "详情", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    @NotEmpty(message = "详情不能为空")
    private String description;

    @Schema(description = "棋子编成", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    private List<OrganizeTree> chessOrganize;


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrganizeTree {
        private String id;
        private Long chessId;
        private String type;
        private String label;
        private String parentId;
        private List<OrganizeTree> children;
    }
}