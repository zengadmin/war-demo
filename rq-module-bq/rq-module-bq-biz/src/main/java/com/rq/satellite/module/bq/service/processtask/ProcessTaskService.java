package com.rq.satellite.module.bq.service.processtask;

import java.util.*;
import javax.validation.*;
import com.rq.satellite.module.bq.controller.admin.processtask.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processtask.ProcessTaskDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;

/**
 * 推演进程命令任务 Service 接口
 *
 * @author bq科技
 */
public interface ProcessTaskService {

    /**
     * 创建推演进程命令任务
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessTask(@Valid ProcessTaskSaveReqVO createReqVO);

    /**
     * 更新推演进程命令任务
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessTask(@Valid ProcessTaskSaveReqVO updateReqVO);

    /**
     * 删除推演进程命令任务
     *
     * @param id 编号
     */
    void deleteProcessTask(Long id);

    /**
     * 获得推演进程命令任务
     *
     * @param id 编号
     * @return 推演进程命令任务
     */
    ProcessTaskDO getProcessTask(Long id);

    /**
     * 获得推演进程命令任务分页
     *
     * @param pageReqVO 分页查询
     * @return 推演进程命令任务分页
     */
    PageResult<ProcessTaskDO> getProcessTaskPage(ProcessTaskPageReqVO pageReqVO);

}