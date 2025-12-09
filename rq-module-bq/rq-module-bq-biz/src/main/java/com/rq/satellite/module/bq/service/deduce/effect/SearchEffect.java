package com.rq.satellite.module.bq.service.deduce.effect;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import lombok.Data;

import java.util.List;

@Data
public class SearchEffect {
    private List<ProcessChessDO> processChessDOList;
    private List<Long> processIdList;
}
