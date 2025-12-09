package com.rq.satellite.module.bq.controller.admin.scenario.vo;

import com.rq.satellite.module.bq.controller.admin.scenario.vo.camp.ScenarioCampSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.chess.ScenarioChessRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.chess.ScenarioChessSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.seat.ScenarioSeatRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.seat.ScenarioSeatSaveReqVO;
import com.rq.satellite.module.bq.enums.CampEnum;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.LinkedList;
import java.util.List;

@Schema(description = "管理后台 - 想定额外信息新增/修改 Request VO")
@Data
public class ScenarioExtraSaveReqVO {

    @ArraySchema(schema = @Schema(description = "想定阵营信息", implementation = ScenarioCampSaveReqVO.class))
    private List<ScenarioCampSaveReqVO> scenarioCamps;

    @ArraySchema(schema = @Schema(description = "红方想定棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessSaveReqVO> scenarioChessRed;

    @ArraySchema(schema = @Schema(description = "蓝方想定棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessSaveReqVO> scenarioChessBlue;


    @ArraySchema(schema = @Schema(description = "红方想定图外棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessSaveReqVO> scenarioOutChessRed;

    @ArraySchema(schema = @Schema(description = "蓝方想定图外棋子列表", implementation = ScenarioChessRespVO.class))
    private List<ScenarioChessSaveReqVO> scenarioOutChessBlue;

    @ArraySchema(schema = @Schema(description = "红方想定席位", implementation = ScenarioSeatRespVO.class))
    private List<ScenarioSeatSaveReqVO> seatsRed;

    @ArraySchema(schema = @Schema(description = "蓝方想定席位", implementation = ScenarioSeatRespVO.class))
    private List<ScenarioSeatSaveReqVO> seatsBlue;

    public List<ScenarioSeatSaveReqVO> getSeats() {
        List<ScenarioSeatSaveReqVO> seats = new LinkedList<>();
        if (seatsRed != null) {
            for (int i = 0; i < seatsRed.size(); i++) {
                ScenarioSeatSaveReqVO vo = seatsRed.get(i);
                vo.setCampCode(CampEnum.RED.getCode());
                vo.setSeatName("席位" + (i + 1));
            }
            seats.addAll(seatsRed);
        }
        if (seatsBlue != null) {
            for (int i = 0; i < seatsBlue.size(); i++) {
                ScenarioSeatSaveReqVO vo = seatsBlue.get(i);
                vo.setCampCode(CampEnum.BLUE.getCode());
                vo.setSeatName("席位" + (i + 1));
            }
            seats.addAll(seatsBlue);
        }
        return seats;
    }

    /**
     * 获取想定棋子列表,包含图外棋子
     *
     */
    public List<ScenarioChessSaveReqVO> getScenarioChess() {
        List<ScenarioChessSaveReqVO> scenarioChess = new LinkedList<>();
        if (scenarioChessRed != null) {
            for (ScenarioChessSaveReqVO vo : scenarioChessRed) {
                vo.setCampCode(CampEnum.RED.getCode());
                vo.setIsDeploy(1);
            }
            scenarioChess.addAll(scenarioChessRed);
        }
        if (scenarioChessBlue != null) {
            for (ScenarioChessSaveReqVO vo : scenarioChessBlue) {
                vo.setCampCode(CampEnum.BLUE.getCode());
                vo.setIsDeploy(1);
            }
            scenarioChess.addAll(scenarioChessBlue);
        }
        // 图外棋子
        if (scenarioOutChessRed != null) {
            for (ScenarioChessSaveReqVO vo : scenarioOutChessRed) {
                vo.setCampCode(CampEnum.RED.getCode());
                vo.setIsDeploy(0);
            }
            scenarioChess.addAll(scenarioOutChessRed);
        }
        if (scenarioOutChessBlue != null) {
            for (ScenarioChessSaveReqVO vo : scenarioOutChessBlue) {
                vo.setCampCode(CampEnum.BLUE.getCode());
                vo.setIsDeploy(0);
            }
            scenarioChess.addAll(scenarioOutChessBlue);
        }
        return scenarioChess;
    }
}
