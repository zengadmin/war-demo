package com.rq.satellite.module.bq.controller.admin.country.vo;

import com.rq.satellite.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 元数据国家分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CountryPageReqVO extends PageParam {

    @Schema(description = "国家/地区名称", example = "王五")
    private String name;

    @Schema(description = "国家代码")
    private String code;

    @Schema(description = "显示名称", example = "赵六")
    private String showName;

    @Schema(description = "国家颜色")
    private String showColor;

    @Schema(description = "国家概述")
    private String summary;

    @Schema(description = "国旗 (1:1)")
    private Integer attachmentId1;

    @Schema(description = "国旗 (4:3)")
    private Integer attachmentId2;

    @Schema(description = "国家战斗力系数")
    private Integer efficiency;

    @Schema(description = "是否初始化数据(1:是, 不可删除; 0:不是)")
    private Integer initialize;

    @Schema(description = "状态", example = "2")
    private Integer status;

}