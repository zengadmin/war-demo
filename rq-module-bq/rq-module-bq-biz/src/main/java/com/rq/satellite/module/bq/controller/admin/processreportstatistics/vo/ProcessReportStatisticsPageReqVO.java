package com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.rq.satellite.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.rq.satellite.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 推演进程统计分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ProcessReportStatisticsPageReqVO extends PageParam {

    @Schema(description = "进程Id", example = "11228")
    private Long processId;

    @Schema(description = "作战级别zy zs", example = "2")
    private String mapType;

    @Schema(description = "阵营类型 blue red")
    private String campCode;

    @Schema(description = "回合id", example = "26281")
    private String roundId;

    @Schema(description = "命令编号")
    private String cmdCode;

    @Schema(description = "推演棋子id", example = "24394")
    private Long processChessId;

    @Schema(description = "目标推演棋子id", example = "12304")
    private Long targetProcessChessId;

    @Schema(description = "被攻击棋子损失等级")
    private Integer lossLevel;

    @Schema(description = "被攻击棋子是否死亡 ：0未 1死")
    private Integer deathStatus;

    @Schema(description = "扩展字段")
    private String data;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}