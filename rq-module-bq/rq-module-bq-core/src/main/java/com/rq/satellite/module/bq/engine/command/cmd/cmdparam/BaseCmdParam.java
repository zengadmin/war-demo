package com.rq.satellite.module.bq.engine.command.cmd.cmdparam;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public abstract class BaseCmdParam implements Serializable {

    // 进程Id
    @NotNull(message = "进程Id不能为空")
    private Long processId;
    // 棋子id
    private Long chessId;
    // 命令编码
    private String cmdCode;
    // 回合id
    private String roundId;
    // 阶段id
    private String stageId;
    // 推演id
    @NotEmpty(message = "推演类型不能为空")
    private String deductionType;
    // 任务id
    private String taskId;
    // 地图id
    private Long mapId;
    // 阵营编码 红方  蓝方
    private String campCode;
}
