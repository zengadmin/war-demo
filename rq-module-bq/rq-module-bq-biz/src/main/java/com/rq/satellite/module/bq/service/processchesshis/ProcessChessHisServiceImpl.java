package com.rq.satellite.module.bq.service.processchesshis;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.processchesshis.vo.ProcessChessHisPageReqVO;
import com.rq.satellite.module.bq.controller.admin.processchesshis.vo.ProcessChessHisRespVO;
import com.rq.satellite.module.bq.controller.admin.processchesshis.vo.ProcessChessHisSaveReqVO;
import com.rq.satellite.module.bq.convert.process.ProcessChessConvert;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.dataobject.processchesshis.ProcessChessHisDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessChessMapper;
import com.rq.satellite.module.bq.dal.mysql.processchesshis.ProcessChessHisMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PROCESS_CHESS_HIS_NOT_EXISTS;

/**
 * 推演进程棋子表历史记录 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
@Slf4j
public class ProcessChessHisServiceImpl implements ProcessChessHisService {

    @Resource
    private ProcessChessHisMapper processChessHisMapper;
    @Resource
    private ProcessChessMapper processChessMapper;

    @Override
    public Long createProcessChessHis(ProcessChessHisSaveReqVO createReqVO) {
        // 插入
        ProcessChessHisDO processChessHis = BeanUtils.toBean(createReqVO, ProcessChessHisDO.class);
        processChessHisMapper.insert(processChessHis);
        // 返回
        return processChessHis.getId();
    }

    @Override
    public void updateProcessChessHis(ProcessChessHisSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessChessHisExists(updateReqVO.getId());
        // 更新
        ProcessChessHisDO updateObj = BeanUtils.toBean(updateReqVO, ProcessChessHisDO.class);
        processChessHisMapper.updateById(updateObj);
    }

    @Override
    public void deleteProcessChessHis(Long id) {
        // 校验存在
        validateProcessChessHisExists(id);
        // 删除
        processChessHisMapper.deleteById(id);
    }

    private void validateProcessChessHisExists(Long id) {
        if (processChessHisMapper.selectById(id) == null) {
            throw exception(PROCESS_CHESS_HIS_NOT_EXISTS);
        }
    }

    @Override
    public ProcessChessHisDO getProcessChessHis(Long id) {
        return processChessHisMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessChessHisDO> getProcessChessHisPage(ProcessChessHisPageReqVO pageReqVO) {
        return processChessHisMapper.selectPage(pageReqVO);
    }


    @Override
    public List<ProcessChessHisDO> getList(ProcessChessHisRespVO respVO) {
        return processChessHisMapper.selectList(respVO);
    }

    /**
     * 保存棋子的历史信息
     * @param processId
     * @param roundId
     * @param mapType
     */
    @Override
    public void saveProcessChessHis(Long processId, Integer roundId,String mapType) {
        List<ProcessChessDO> list = processChessMapper.selectList(new ProcessChessSaveReqVO().setProcessId(processId).setMapType(mapType));
        List<ProcessChessHisDO> listHis = new ArrayList<>();
        for (ProcessChessDO processChessDO : list) {
            ProcessChessHisDO his = ProcessChessConvert.INSTANCE.convertToHis(processChessDO);
            his.setId(null);
            his.setProcessChessId(processChessDO.getId());
            his.setRoundId(roundId);
            listHis.add(his);
//            processChessHisMapper.insert(his);
        }
        processChessHisMapper.insert(listHis);
    }

}