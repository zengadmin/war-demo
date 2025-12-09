package com.rq.satellite.module.bq.controller.admin.processreport.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 推演进程战报记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProcessReportPageReqVO extends PageParam {

    @Schema(description = "进程Id", example = "10199")
    private Integer processId;

    @Schema(description = " zy zs", example = "2")
    private String mapType;

    @Schema(description = "阵营类型 blue red")
    private String campCode;

    @Schema(description = "回合id", example = "7175")
    private String roundId;

    @Schema(description = "棋子id", example = "16603")
    private Long chessId;

    @Schema(description = "棋子名称", example = "芋艿")
    private String chessName;

    @Schema(description = "棋子图片", example = "https://www.qworldmap.com")
    private String attachmentUrl;

    @Schema(description = "命令编号")
    private String cmdCode;

    @Schema(description = "扩展字段")
    private String data;

    @Schema(description = "战报结果")
    private String reportResult;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}