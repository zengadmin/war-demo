package com.rq.satellite.module.bq.engine.annotation;

import com.rq.satellite.module.bq.enums.CmdCodeEnums;

import java.lang.annotation.*;


/**
 * @author
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface CmdHandlerType {
    /**
     * 命令code
     */
    CmdCodeEnums value() default CmdCodeEnums.UNKNOWN;
}
