package com.rq.satellite.module.bq.controller.admin.scenario.vo;

import com.rq.satellite.module.bq.controller.admin.scenario.vo.chess.ScenarioChessRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.seat.ScenarioSeatRespVO;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.LinkedList;
import java.util.List;

@Schema(description = "管理后台 - 想定额外信息 Response VO")
@Data
public class ScenarioExtraRespVO {

//    @Schema(description = "红方想定阵营信息", implementation = ScenarioCampRespVO.class)
//    private ScenarioCampRespVO scenarioCampsRed = new ScenarioCampRespVO();
//
//    @Schema(description = "蓝方想定阵营信息", implementation = ScenarioCampRespVO.class)
//    private ScenarioCampRespVO scenarioCampsBlue = new ScenarioCampRespVO();

    @ArraySchema(schema = @Schema(description = "红方想定棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessRespVO> scenarioChessRed = new LinkedList<>();

    @ArraySchema(schema = @Schema(description = "蓝方想定棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessRespVO> scenarioChessBlue = new LinkedList<>();


    @ArraySchema(schema = @Schema(description = "红方想定图外棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessRespVO> scenarioOutChessRed = new LinkedList<>();

    @ArraySchema(schema = @Schema(description = "蓝方想定图外棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessRespVO> scenarioOutChessBlue = new LinkedList<>();

    @ArraySchema(schema = @Schema(description = "红方想定席位", implementation = ScenarioSeatRespVO.class))
    private List<ScenarioSeatRespVO> seatsRed = new LinkedList<>();

    @ArraySchema(schema = @Schema(description = "蓝方想定席位", implementation = ScenarioSeatRespVO.class))
    private List<ScenarioSeatRespVO> seatsBlue = new LinkedList<>();

//    public List<ScenarioCampRespVO> getScenarioCamps() {
//        List<ScenarioCampRespVO> seats = new LinkedList<>();
//        seats.add(scenarioCampsRed);
//        seats.add(scenarioCampsBlue);
//        return seats;
//    }


}
