package com.rq.satellite.module.bq.service.deduce.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
public class PushDTO  extends BasePush implements Serializable {
    /**
     * 推送数据
     */
    private Object pushData;
    /**
     * 推送编码
     */
    private String pushCode;



}
