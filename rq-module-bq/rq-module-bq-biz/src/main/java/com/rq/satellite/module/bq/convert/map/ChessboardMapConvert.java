package com.rq.satellite.module.bq.convert.map;

import com.rq.satellite.module.bq.controller.admin.map.dto.ChessboardMapDTO;
import com.rq.satellite.module.bq.controller.admin.map.vo.ChessboardMapVO;
import com.rq.satellite.module.bq.dal.dataobject.map.ChessboardMapDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ChessboardMapConvert {

    ChessboardMapConvert INSTANCE = Mappers.getMapper(ChessboardMapConvert.class);

    ChessboardMapDO convert2DO(ChessboardMapDTO bean);

    ChessboardMapDO convert2DO(ChessboardMapVO bean);

    ChessboardMapVO convert2VO(ChessboardMapDO bean);

    ChessboardMapDTO convert2DTO(ChessboardMapDO bean);
}
