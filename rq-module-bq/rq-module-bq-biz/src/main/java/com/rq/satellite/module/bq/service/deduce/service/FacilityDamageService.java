package com.rq.satellite.module.bq.service.deduce.service;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;

public interface FacilityDamageService {
    Integer calculateFacilityDamage(ProcessChessDO processChessDO, Hexagon hexagon, String cmdCode, Boolean isDirectHit);
}
