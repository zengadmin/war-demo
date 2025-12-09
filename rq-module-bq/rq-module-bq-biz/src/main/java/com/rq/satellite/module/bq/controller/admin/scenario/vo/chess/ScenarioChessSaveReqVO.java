package com.rq.satellite.module.bq.controller.admin.scenario.vo.chess;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 想定棋子新增/修改 Request VO")
@Data
public class ScenarioChessSaveReqVO {

    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "23653")
    private Long id;

    @Schema(description = "想定Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "10866")
    @NotNull(message = "想定Id不能为空")
    private Long scenarioId;


    @Schema(description = "棋子表id", requiredMode = Schema.RequiredMode.REQUIRED, example = "9466")
    @NotNull(message = "棋子表id不能为空")
    private Long chessId;

    @Schema(description = "想定席位id", requiredMode = Schema.RequiredMode.REQUIRED, example = "9466")
    private Long scenarioSeatId;

    @Schema(description = "棋子名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @NotEmpty(message = "棋子名称不能为空")
    private String chessName;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "类型不能为空")
    private String mapType;

    @Schema(description = "棋子树id", example = "13874")
    private String treeId;

    @Schema(description = "棋子树父id", example = "14644")
    private String treeParentId;

    @Schema(description = "棋子类型 1-棋子 2-设施", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
//    @NotNull(message = "棋子类型 1-棋子 2-设施不能为空")
    private Integer chessType;

    @Schema(description = "单位类型（海 陆 天 空）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
//    @NotEmpty(message = "单位类型（海 陆 天 空）不能为空")
    private String unitType;

    @Schema(description = "作战类别", example = "2")
    private String fightType;

    @Schema(description = "剪影图片", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "剪影图片不能为空")
    private String attachment;

    @Schema(description = "图片地址")
    private String picUrl;

    @Schema(description = "阵营类型（行动人员，行动目标）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "阵营类型（行动人员，行动目标）不能为空")
    private String campCode;

    @Schema(description = "推演方Id", example = "13515")
    private Integer countryId;

    @Schema(description = "父节点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12288")
//    @NotNull(message = "父节点ID不能为空")
    private Long parentId;

    @Schema(description = "是否部署（1：是）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否部署不能为空")
    private Integer isDeploy;

    @Schema(description = "父级code#自己code#", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "父级code#自己code#不能为空")
    private String node;

    @Schema(description = "级别")
    private Integer lv;

    @Schema(description = "经度")
    private String lon;

    @Schema(description = "纬度")
    private String lat;

    @Schema(description = "高")
    private String z;

    @Schema(description = "素材id", example = "2446")
    private Long materialId;

    @Schema(description = "六角格id", example = "21315")
    private String hexId;

    @Schema(description = "棋子模板id", example = "30219")
    private Long chessTemplateId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "数据版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ver;

}