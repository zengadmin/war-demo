package com.rq.satellite.module.bq.service.processtask;

import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.rq.satellite.module.bq.controller.admin.processtask.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processtask.ProcessTaskDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.util.object.BeanUtils;

import com.rq.satellite.module.bq.dal.mysql.processtask.ProcessTaskMapper;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;

/**
 * 推演进程命令任务 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
public class ProcessTaskServiceImpl implements ProcessTaskService {

    @Resource
    private ProcessTaskMapper processTaskMapper;

    @Override
    public Long createProcessTask(ProcessTaskSaveReqVO createReqVO) {
        // 插入
        ProcessTaskDO processTask = BeanUtils.toBean(createReqVO, ProcessTaskDO.class);
        processTaskMapper.insert(processTask);
        // 返回
        return processTask.getId();
    }

    @Override
    public void updateProcessTask(ProcessTaskSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessTaskExists(updateReqVO.getId());
        // 更新
        ProcessTaskDO updateObj = BeanUtils.toBean(updateReqVO, ProcessTaskDO.class);
        processTaskMapper.updateById(updateObj);
    }

    @Override
    public void deleteProcessTask(Long id) {
        // 校验存在
        validateProcessTaskExists(id);
        // 删除
        processTaskMapper.deleteById(id);
    }

    private void validateProcessTaskExists(Long id) {
        if (processTaskMapper.selectById(id) == null) {
            throw exception(PROCESS_TASK_NOT_EXISTS);
        }
    }

    @Override
    public ProcessTaskDO getProcessTask(Long id) {
        return processTaskMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessTaskDO> getProcessTaskPage(ProcessTaskPageReqVO pageReqVO) {
        return processTaskMapper.selectPage(pageReqVO);
    }

}