package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class AssaultParamVO extends BaseCmdParam {
    /**
     * 联合突击的棋子id,不含主体棋子
     */
    private List<Long> chessIdList;

    /**
     * 目标六角格id
     */
    private String targetHexId;

    /**
     * 联合突击唯一标识
     */
    private String uuid;


    /**
     * 阵亡的棋子id
     */
    private List< Long> deathChessIdList;


    /**
     * 攻击的棋子名称,逗号分隔
     */
    private String attackChessNames;

    /**
     * 防御方棋子名称,逗号分隔
     */
    private String defenseChessNames;

    /**
     * 攻击结果
     */
    private String result;

    /**
     * 是否已处理
     */
    private boolean isHandled;

    /**
     * 设施损失
     */
    private Integer facilityDamage;

    /**
     * 攻击类型
     */
    private String attackType;

    /**
     * 撤退的棋子,id：六角格id
     */
    private Map<Long,String> retreatChess;
}
