package com.rq.satellite.module.bq.service.processreport;

import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import com.rq.satellite.module.bq.controller.admin.processreport.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.processreport.ProcessReportDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;
import com.rq.satellite.framework.common.util.object.BeanUtils;

import com.rq.satellite.module.bq.dal.mysql.processreport.ProcessReportMapper;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;

/**
 * 推演进程战报记录 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
public class ProcessReportServiceImpl implements ProcessReportService {

    @Resource
    private ProcessReportMapper processReportMapper;

    @Override
    public Long createProcessReport(ProcessReportSaveReqVO createReqVO) {
        // 插入
        ProcessReportDO processReport = BeanUtils.toBean(createReqVO, ProcessReportDO.class);
        processReportMapper.insert(processReport);
        // 返回
        return processReport.getId();
    }

    @Override
    public void updateProcessReport(ProcessReportSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessReportExists(updateReqVO.getId());
        // 更新
        ProcessReportDO updateObj = BeanUtils.toBean(updateReqVO, ProcessReportDO.class);
        processReportMapper.updateById(updateObj);
    }

    @Override
    public void deleteProcessReport(Long id) {
        // 校验存在
        validateProcessReportExists(id);
        // 删除
        processReportMapper.deleteById(id);
    }

    private void validateProcessReportExists(Long id) {
        if (processReportMapper.selectById(id) == null) {
            throw exception(PROCESS_REPORT_NOT_EXISTS);
        }
    }

    @Override
    public ProcessReportDO getProcessReport(Long id) {
        return processReportMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessReportDO> getProcessReportPage(ProcessReportPageReqVO pageReqVO) {
        return processReportMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProcessReportDO> getProcessReportList(ProcessReportRespVO respVO) {
        return processReportMapper.selectList(respVO);
    }

}