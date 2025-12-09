package com.rq.satellite.module.bq.convert.process;

import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.processchesshis.ProcessChessHisDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ProcessChessConvert {
    ProcessChessConvert INSTANCE = Mappers.getMapper(ProcessChessConvert.class);

    ProcessChessHisDO convertToHis(ProcessChessDO processChessDO);
}
