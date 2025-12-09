package com.rq.satellite.module.bq.controller.admin.command.vo;

import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import lombok.Data;

import java.util.List;

@Data

public class PathVO {
    /**
     * 实际可到达的点
     */
    Hexagon realyEndHexagon;
    /**
     * 机动路径
     */
    List<Hexagon> hexagonList;
}
