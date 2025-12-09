package com.rq.satellite.module.bq.engine.enums;

import lombok.Getter;

/**
 * 裁决流程枚举：定义ZS/ZY流程的指令顺序与优先级（优先级值越小，执行越靠前）
 */
@Getter
public enum DeductionFlowEnum {
    // ZS裁决流程
    ZS_FLOW_TURN_ORDER(1, "先后手判别", "TURN_ORDER", 1),
    ZS_FLOW_FIRST_DIRECT_AIM(2, "先手直瞄", "FIRST_DIRECT_AIM", 2),
    ZS_FLOW_SECOND_DIRECT_AIM(3, "后手直瞄", "SECOND_DIRECT_AIM", 3),
    ZS_FLOW_FIRST_INDIRECT_AIM(4, "先手间瞄", "FIRST_INDIRECT_AIM", 4),
    ZS_FLOW_SECOND_INDIRECT_AIM(5, "后手间瞄", "SECOND_INDIRECT_AIM", 5),
    ZS_FLOW_FIRST_MOBILE(6, "先手方机动", "FIRST_MOBILE", 6),
    ZS_FLOW_SECOND_MOBILE(7, "后手方机动", "SECOND_MOBILE", 7),
    ZS_FLOW_RECONNAISSANCE(8, "侦察", "RECONNAISSANCE", 8),
    ZS_FLOW_MATERIAL_MONITOR(9, "物资监测", "MATERIAL_MONITOR", 9),
    ZS_FLOW_MATERIAL_FS(10, "物质FS", "MATERIAL_FS", 10),
    ZS_FLOW_MORALE_IMPACT(11, "士气影响", "MORALE_IMPACT", 11),
    ZS_FLOW_MATERIAL_DIFFUSE(12, "物质扩散", "MATERIAL_DIFFUSE", 12),

    // ZY裁决流程
    ZY_FLOW_TURN_ORDER(1, "先后手判别", "TURN_ORDER", 1),
    ZY_FLOW_FIRST_DIRECT_AIM(2, "先手直瞄", "FIRST_DIRECT_AIM", 2),
    ZY_FLOW_SECOND_DIRECT_AIM(3, "后手直瞄", "SECOND_DIRECT_AIM", 3),
    ZY_FLOW_FIRST_INDIRECT_AIM(4, "先手间瞄", "FIRST_INDIRECT_AIM", 4),
    ZY_FLOW_SECOND_INDIRECT_AIM(5, "后手间瞄", "SECOND_INDIRECT_AIM", 5),
    ZY_FLOW_FIRST_MOBILE(6, "先手方机动", "FIRST_MOBILE", 6),
    ZY_FLOW_SECOND_MOBILE(7, "后手方机动", "SECOND_MOBILE", 7),
    ZY_FLOW_RECONNAISSANCE(8, "侦察", "RECONNAISSANCE", 8),
    ZY_FLOW_MATERIAL_MONITOR(9, "物资监测", "MATERIAL_MONITOR", 9),
    ZY_FLOW_MATERIAL_FS(10, "物质FS", "MATERIAL_FS", 10),
    ZY_FLOW_MORALE_IMPACT(11, "士气影响", "MORALE_IMPACT", 11),
    ZY_FLOW_MATERIAL_DIFFUSE(12, "物质扩散", "MATERIAL_DIFFUSE", 12);

    // 流程序号（对应文档中的“序号”列）
    private final Integer flowNo;
    // 流程名称（对应文档中的“指令”列）
    private final String flowName;
    // 命令编码（与BaseCmdParam的cmdCode对应）
    private final String cmdCode;
    // 执行优先级（值越小，执行越靠前）
    private final Integer priority;

    DeductionFlowEnum(Integer flowNo, String flowName, String cmdCode, Integer priority) {
        this.flowNo = flowNo;
        this.flowName = flowName;
        this.cmdCode = cmdCode;
        this.priority = priority;
    }

    /**
     * 根据裁决类型（ZS/ZY）和命令编码，获取执行优先级
     * @param deductionType 裁决类型（ZS/ZY）
     * @param cmdCode 命令编码
     * @return 执行优先级（无匹配时返回默认低优先级100）
     */
    public static Integer getPriorityByTypeAndCmdCode(String deductionType, String cmdCode) {
        // 裁决类型大写
        deductionType=deductionType.toUpperCase();
        for (DeductionFlowEnum flowEnum : values()) {
            // 匹配裁决类型（枚举名前缀）和命令编码
            if (flowEnum.name().startsWith(deductionType + "_FLOW_") && flowEnum.cmdCode.equals(cmdCode)) {
                return flowEnum.priority;
            }
        }
        return 100;
    }
}