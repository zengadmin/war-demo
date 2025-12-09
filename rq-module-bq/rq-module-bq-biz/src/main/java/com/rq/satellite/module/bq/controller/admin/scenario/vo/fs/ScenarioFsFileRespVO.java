package com.rq.satellite.module.bq.controller.admin.scenario.vo.fs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 想定fs文件 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ScenarioFsFileRespVO {

    @Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED, example = "22662")
    private Long id;

    @Schema(description = "想定id", example = "23603")
    private Long scenarioId;

    @Schema(description = "地图类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "zs")
    private String mapType;

    @Schema(description = "压缩包文件名称", example = "王五")
    private String fileName;

    @Schema(description = "小时数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Double hour;

    @Schema(description = "fs数据")
    private Map<String,Double> fsData;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;


    private List<Long> idList;


    /**
     * fs数据最小值
     */
    private Double minValue;

    /**
     * fs数据最大值
     */
    private Double maxValue;

    /**
     * 文件项列表
     */
    private List<FileItemVO> zsFileItemList;
    private List<FileItemVO> zyFileItemList;

}