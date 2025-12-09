package com.rq.satellite.module.bq.service.processfsfile;


import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFilePageReqVO;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFileRespVO;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFileSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.processfsfile.ProcessFsFileDO;

import javax.validation.Valid;

/**
 * 进程fs文件 Service 接口
 *
 * @author bq科技
 */
public interface ProcessFsFileService {

    /**
     * 创建进程fs文件
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessFsFile(@Valid ProcessFsFileSaveReqVO createReqVO);

    /**
     * 更新进程fs文件
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessFsFile(@Valid ProcessFsFileSaveReqVO updateReqVO);

    /**
     * 删除进程fs文件
     *
     * @param id 编号
     */
    void deleteProcessFsFile(Long id);

    /**
     * 获得进程fs文件
     *
     * @param id 编号
     * @return 进程fs文件
     */
    ProcessFsFileDO getProcessFsFile(Long id);

    /**
     * 获得进程fs文件分页
     *
     * @param pageReqVO 分页查询
     * @return 进程fs文件分页
     */
    PageResult<ProcessFsFileDO> getProcessFsFilePage(ProcessFsFilePageReqVO pageReqVO);
    /**
     * 通过进程id获取文件信息
     * @param processId 想定id
     */
    ProcessFsFileRespVO getFileInfoByProcessId(Long processId);
    /**
     * 根据泄露六角格ID,修正fs数据
     * @param processId 进程id
     * @param facilityLossHexId 设施泄露六角格ID
     */
    void updateFsData(Long processId,String facilityLossHexId,String zyEquipmentPoint);

    /**
     * 获得历史进程fs文件
     *
     * @param processId   进程id
     * @param mapType     地图类型
     * @param roundNumber
     * @return 进程fs文件
     */
    ProcessFsFileDO getHisProcessFsFile(Long processId, String mapType, Integer roundNumber);
}