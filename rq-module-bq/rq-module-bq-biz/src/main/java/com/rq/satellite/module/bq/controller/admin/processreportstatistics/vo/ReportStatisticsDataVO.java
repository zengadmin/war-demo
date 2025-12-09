package com.rq.satellite.module.bq.controller.admin.processreportstatistics.vo;


import lombok.Data;

import java.util.List;

@Data
public class ReportStatisticsDataVO {
    //死亡
    List<ReportStatisticsVO> redDeath;
    List<ReportStatisticsVO> blueDeath;
    //受损
    List<ReportStatisticsVO> redDamaged;
    List<ReportStatisticsVO> blueDamaged;
    //完好
    List<ReportStatisticsVO> redIntact;
    List<ReportStatisticsVO> blueIntact;
    //综合统计
    List<ReportStatisticsVO> redComprehensive;
    List<ReportStatisticsVO> blueComprehensive;
    int roundNum;
}
