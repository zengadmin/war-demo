package com.rq.satellite.module.bq.controller.admin.chess.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.rq.satellite.module.bq.dal.dataobject.chessdata.ChessDataDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 棋子 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ChessRespVO {

    @Schema(description = "[Id]", requiredMode = Schema.RequiredMode.REQUIRED, example = "2277")
    @ExcelProperty("[Id]")
    private Long id;

    @Schema(description = "棋子模板id", requiredMode = Schema.RequiredMode.REQUIRED, example = "2222")
    @ExcelProperty("棋子模板id")
    private Long chessTemplateId;

    @Schema(description = "模型id", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("模型id")
    private String modelCode;

    @Schema(description = "类型", example = "zs")
    @ExcelProperty("类型")
    private String mapType;

    @Schema(description = "阵营", example = "红方")
    @ExcelProperty("阵营")
    private String campCode;

    @Schema(description = "国家ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotEmpty(message = "国家ID不能为空")
    private Integer countryId;
    @Schema(description = "棋子名", requiredMode = Schema.RequiredMode.REQUIRED, example = "中国")
    @ExcelProperty("国家名")
    private String countryName;
    @Schema(description = "棋子名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("棋子名")
    private String name;

    @Schema(description = "棋子描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "棋子描述")
    @ExcelProperty("其中描述")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "棋子模板数据")
    @ExcelProperty("棋子模板数据")
    private List<ChessDataDO> chessDataRespVOList;
}