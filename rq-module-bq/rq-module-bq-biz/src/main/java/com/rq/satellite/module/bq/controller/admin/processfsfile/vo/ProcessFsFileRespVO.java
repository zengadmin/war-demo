package com.rq.satellite.module.bq.controller.admin.processfsfile.vo;

import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.FileItemVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 进程fs文件 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ProcessFsFileRespVO {

    @Schema(description = "主键id", requiredMode = Schema.RequiredMode.REQUIRED, example = "26597")
    @ExcelProperty("主键id")
    private Long id;

    @Schema(description = "想定id", example = "6319")
    @ExcelProperty("想定id")
    private Long processId;

    @Schema(description = "想定id", example = "20330")
    @ExcelProperty("想定id")
    private Long scenarioId;

    @Schema(description = "地图id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("地图id")
    private String mapType;

    @Schema(description = "压缩包文件名称", example = "王五")
    @ExcelProperty("压缩包文件名称")
    private String fileName;

    @Schema(description = "小时数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("小时数")
    private Double hour;

    @Schema(description = "fs数据")
    private Map<String,Double> fsData;

    @Schema(description = "最小值")
    @ExcelProperty("最小值")
    private Double minValue;

    @Schema(description = "最大值")
    @ExcelProperty("最大值")
    private Double maxValue;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
    private List<Long> idList;

    /**
     * 文件项列表
     */
    private List<FileItemVO> zsFileItemList;
    private List<FileItemVO> zyFileItemList;
}