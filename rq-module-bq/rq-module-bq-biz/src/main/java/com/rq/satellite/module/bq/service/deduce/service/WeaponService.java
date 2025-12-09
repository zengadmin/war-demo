package com.rq.satellite.module.bq.service.deduce.service;

import com.rq.satellite.module.bq.controller.admin.command.vo.LightWeaponParamVO;

public interface WeaponService {
    void executeWeaponCmd(LightWeaponParamVO param, Integer baseFirepower);
}
