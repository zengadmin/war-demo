package com.rq.satellite.module.bq.service.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.ProcessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;

import javax.validation.Valid;

/**
 * 推演进程 Service 接口
 *
 * @author 睿淇科技
 */
public interface ProcessService {

    /**
     * 创建推演进程
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcess(@Valid ProcessSaveReqVO createReqVO);

    /**
     * 更新推演进程
     *
     * @param updateReqVO 更新信息
     */
    void updateProcess(@Valid ProcessSaveReqVO updateReqVO);

    /**
     * 更新
     *
     */
    void update(@Valid ProcessDO processDO);

    /**
     * 删除推演进程
     *
     * @param id 编号
     */
    void deleteProcess(Long id);

    /**
     * 获得推演进程
     *
     * @param id 编号
     * @return 推演进程
     */
    ProcessDO getProcess(Long id);

    /**
     * 获得推演进程分页
     *
     * @param pageReqVO 分页查询
     * @return 推演进程分页
     */
    PageResult<ProcessDO> getProcessPage(ProcessPageReqVO pageReqVO);

    /**
     * 获取当前fs物质文件id
     * @param id 进程id
     * @return
     */
    ProcessRespVO getProcessFsFileId(Long id);
}