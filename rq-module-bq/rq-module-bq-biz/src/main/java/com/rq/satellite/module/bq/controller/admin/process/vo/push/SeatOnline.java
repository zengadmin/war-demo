package com.rq.satellite.module.bq.controller.admin.process.vo.push;

import lombok.Data;

@Data
public class SeatOnline {
    private Long seatId;
    private Long userId;
    private String userName;
    private Boolean ifOnline;
}
