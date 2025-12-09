package com.rq.satellite.module.bq.dal.mysql.processmatter;

import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.module.bq.dal.dataobject.processmatter.ProcessMatterDO;
import org.apache.ibatis.annotations.Mapper;


@Mapper
public interface ProcessMatterMapper extends BaseMapperX<ProcessMatterDO> {


   default ProcessMatterDO selectByProcessChessIdAndRoundNumber(Long processChessId, int roundNumber){
       return selectOne(ProcessMatterDO::getProcessChessId,processChessId,ProcessMatterDO::getRoundNumber,roundNumber);
   }
}