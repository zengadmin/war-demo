package com.rq.satellite.module.bq.service.deduce.service;

import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;

public interface FirePowerService {
    Integer getLightBaseFirepower(ChessEntityVO attackerProps, int distance);

    Integer getHeavyBaseFirepower(ChessEntityVO attackerProps, int distance);
}
