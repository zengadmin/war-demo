package com.rq.satellite.module.bq.controller.admin.chesstemplate.bo;

import lombok.Data;

@Data
public class ChessTemplateAttr {
    /**
     * 属性编码
     */
    private String attributeCode;
    /**
     * 属性数据
     */
    private Object data;
    /**
     * 实例ID
     */
    private Long instanceId;
    /**
     * 模型编码
     */
    private String modelCode;
}
