package com.rq.satellite.module.bq.controller.admin.command.vo;


import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.engine.command.cmd.cmdparam.BaseCmdParam;
import com.rq.satellite.module.bq.service.deduce.effect.MoveWeaponDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.LinkedList;
import java.util.List;


@Data
@Schema(description = "命令下达 - 机动参数")
public class MoveParamVO extends BaseCmdParam {
    /**
     * 选择的路线点
     */
    private List<String> endHexagonList;
    /**
     * 下达命令中可以机动的路径
     */
    private LinkedList<String> path;
    /**
     * 裁决国政中最终的移动路径
     */
    private LinkedList<String> movePath;

    private Boolean dieFlag;

   private List<MoveWeaponDTO> moveWeaponDTOList;
}
