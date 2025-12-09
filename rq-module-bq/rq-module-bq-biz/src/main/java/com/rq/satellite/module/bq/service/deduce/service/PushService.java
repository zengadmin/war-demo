package com.rq.satellite.module.bq.service.deduce.service;

import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;

public interface PushService {
    void pushData(PushDTO pushDTO);
}
