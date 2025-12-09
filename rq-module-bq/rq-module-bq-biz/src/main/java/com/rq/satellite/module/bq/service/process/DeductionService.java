package com.rq.satellite.module.bq.service.process;

import com.rq.satellite.module.bq.controller.admin.process.vo.fs.FsSearchInfoVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;

import java.util.List;

/**
 * 推演 Service 接口
 *
 */
public interface DeductionService {

    //开始推演
    void start(Long processId);


    List<ProcessChessDO> getSearchChess(Long processId, String deductionType, String campCode);

    /**
     * 结束进程
     *
     * @param processId 进程id
     */
    void endProcess(Long processId);


    FsSearchInfoVO getSearchFs(Long processId, String mapType, String campCode);

}