package com.rq.satellite.module.bq.dal.mysql.chessdata;

import com.rq.satellite.framework.mybatis.core.mapper.BaseMapperX;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.dal.dataobject.chessdata.ChessDataDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 棋子数据 Mapper
 *
 * @author 睿淇科技
 */
@Mapper
public interface ChessDataMapper extends BaseMapperX<ChessDataDO> {


    default List<ChessDataDO> selectByInstanceId(Long instanceId) {
        return selectList(new LambdaQueryWrapperX<ChessDataDO>()
                .eq(ChessDataDO::getInstanceId, instanceId));
    }
}