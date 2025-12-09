package com.rq.satellite.module.bq.service.processchesshis;

import java.util.*;
import javax.validation.*;
import com.rq.satellite.module.bq.controller.admin.processchesshis.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processchesshis.ProcessChessHisDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;

/**
 * 推演进程棋子表历史记录 Service 接口
 *
 * @author bq科技
 */
public interface ProcessChessHisService {

    /**
     * 创建推演进程棋子表历史记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessChessHis(@Valid ProcessChessHisSaveReqVO createReqVO);

    /**
     * 更新推演进程棋子表历史记录
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessChessHis(@Valid ProcessChessHisSaveReqVO updateReqVO);

    /**
     * 删除推演进程棋子表历史记录
     *
     * @param id 编号
     */
    void deleteProcessChessHis(Long id);

    /**
     * 获得推演进程棋子表历史记录
     *
     * @param id 编号
     * @return 推演进程棋子表历史记录
     */
    ProcessChessHisDO getProcessChessHis(Long id);

    /**
     * 获得推演进程棋子表历史记录分页
     *
     * @param pageReqVO 分页查询
     * @return 推演进程棋子表历史记录分页
     */
    PageResult<ProcessChessHisDO> getProcessChessHisPage(ProcessChessHisPageReqVO pageReqVO);

    List<ProcessChessHisDO> getList(ProcessChessHisRespVO respVO);

    void saveProcessChessHis(Long processId,Integer roundId,String mapType);

}