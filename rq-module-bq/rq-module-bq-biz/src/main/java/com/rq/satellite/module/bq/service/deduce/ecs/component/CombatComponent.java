package com.rq.satellite.module.bq.service.deduce.ecs.component;

import com.rq.satellite.module.bq.service.deduce.effect.MoveWeaponDTO;
import lombok.Data;

import java.util.List;

@Data
public class CombatComponent {
    private List<MoveWeaponDTO> moveWeaponDTOList;
    private boolean isDead;
}