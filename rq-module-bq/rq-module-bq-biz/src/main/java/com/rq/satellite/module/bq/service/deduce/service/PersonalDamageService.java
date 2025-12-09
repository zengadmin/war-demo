package com.rq.satellite.module.bq.service.deduce.service;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;

public interface PersonalDamageService {
    Integer calculatePersonalDamage(ProcessChessDO processChessDO, Long mapId);
}
