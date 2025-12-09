package com.rq.satellite.module.bq.service.deduce.handler.zs.state;

import cn.hutool.core.util.StrUtil;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.command.vo.StateTransitionParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import com.rq.satellite.module.bq.service.deduce.handler.AbstractBusinessHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_STATE_TRANSITION)
public class StateTransitionHandler  extends AbstractBusinessHandler<StateTransitionParamVO> {
    @Override
    public void executeCommand(StateTransitionParamVO param) {

    }

    @Override
    public void commandResult(StateTransitionParamVO param) {

    }

    @Override
    protected CommonResult cmdValidate(StateTransitionParamVO param) {
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        if (DeathStatusEnum.DEATH.getCode().equals(processChess.getDeathStatus())){
            throw new IllegalArgumentException("棋子已死亡，无法操作");
        }
        String status = param.getStatus();
        if (StrUtil.isBlank( status)){
            throw new IllegalArgumentException("请指定棋子状态");
        }

        // 直接修改
        processChess.setStatus(status);
        processChessService.updateProcessChessData(processChess);
        log.info("棋子 {} 状态已修改为 {}", processChess.getId(), status);

        super.deleteCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult sendCmd(StateTransitionParamVO param) {
       // super.addCommand(param);
        return CommonResult.success();
    }
}
