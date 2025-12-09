package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "命令下达 -  状态转换")
public class StateTransitionParamVO  extends BaseCmdParam {
    /**
     * 状态
     */
    private String status;
}
