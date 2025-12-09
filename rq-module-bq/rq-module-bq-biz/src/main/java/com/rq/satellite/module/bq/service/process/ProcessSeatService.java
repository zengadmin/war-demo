package com.rq.satellite.module.bq.service.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessSeatDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 推演进程席位 Service 接口
 *
 * @author bq科技
 */
public interface ProcessSeatService {

    /**
     * 创建推演进程席位
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessSeat(@Valid ProcessSeatSaveReqVO createReqVO);

    /**
     * 更新推演进程席位
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessSeat(@Valid ProcessSeatSaveReqVO updateReqVO);

    /**
     * 删除推演进程席位
     *
     * @param id 编号
     */
    void deleteProcessSeat(Long id);

    /**
     * 获得推演进程席位
     *
     * @param id 编号
     * @return 推演进程席位
     */
    ProcessSeatDO getProcessSeat(Long id);

    /**
     * 获得推演进程席位分页
     *
     * @param pageReqVO 分页查询
     * @return 推演进程席位分页
     */
    PageResult<ProcessSeatDO> getProcessSeatPage(ProcessSeatPageReqVO pageReqVO);

    /**
     * 获得推演进程席位列表
     *
     * @return:
     */
    List<ProcessSeatDO> getProcessSeatList(ProcessSeatPageReqVO pageReqVO);

    /**
     * 根据processId 获取 所有坐席Id集合
     */
    List<Long> getProcessSeatIdList(Long processId);

    void joinSeat(Long seatId, Long processId);
}