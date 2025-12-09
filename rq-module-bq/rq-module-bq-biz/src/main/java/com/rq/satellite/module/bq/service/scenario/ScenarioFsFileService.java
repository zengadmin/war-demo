package com.rq.satellite.module.bq.service.scenario;

import javax.validation.*;

import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFilePageReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFileRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFileSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioFsFileDO;
import com.rq.satellite.framework.common.pojo.PageResult;

import java.io.IOException;

/**
 * 想定fs文件 Service 接口
 *
 * @author bq科技
 */
public interface ScenarioFsFileService {

    /**
     * 获得想定fs文件
     *
     * @param id 编号
     * @return 想定fs文件
     */
    ScenarioFsFileDO getScenarioFsFile(Long id);

    /**
     * 获得想定fs文件分页
     *
     * @param pageReqVO 分页查询
     * @return 想定fs文件分页
     */
    PageResult<ScenarioFsFileDO> getScenarioFsFilePage(ScenarioFsFilePageReqVO pageReqVO);

    /**
     * 通过想定id获取文件信息
     * @param scenarioId 想定id
     */
    ScenarioFsFileRespVO getFileInfoByScenarioId(Long scenarioId);

}