package com.rq.satellite.module.bq.engine.command.handler;



import com.rq.satellite.framework.common.exception.enums.GlobalErrorCodeConstants;
import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import lombok.extern.slf4j.Slf4j;

import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.ENGINE_HANDLER_ERROR;


@Slf4j
public abstract class AbstractCmdHandler<T extends BaseCmdParam> extends AbstractCmdBaseHandler<T> {


    @Override
    public CommonResult send(T param) {
        CommonResult commonResult = this.cmdValidate(param);
        if (!commonResult.getCode().equals(GlobalErrorCodeConstants.SUCCESS.getCode())) {
            return commonResult;
        }
        return this.sendCmd(param);
    }


    @Override
    public CommonResult handle(T param) {
        try {
            return this.doHandle(param);
        } catch (Exception e) {
            e.printStackTrace();
            return CommonResult.error(ENGINE_HANDLER_ERROR);
        }
    }


    protected abstract CommonResult cmdValidate(T param);

    /**
     * 命令下达
     *
     * @param param
     * @return
     */
    protected abstract CommonResult sendCmd(T param);

}
