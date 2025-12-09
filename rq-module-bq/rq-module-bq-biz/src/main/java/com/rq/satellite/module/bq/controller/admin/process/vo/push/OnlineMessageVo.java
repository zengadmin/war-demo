package com.rq.satellite.module.bq.controller.admin.process.vo.push;

import lombok.Data;

import java.util.Date;

@Data
public class OnlineMessageVo {

    private Long userId;

    private String username;

    private String message;

    private Date onlineTime;
}
