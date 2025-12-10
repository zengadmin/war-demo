package com.rq.satellite.module.bq.service.deduce.ecs.component;

import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import lombok.Data;

@Data
public class StatusComponent {
    private ChessStatusEnums status;
    private DeathStatusEnum deathStatus;
}