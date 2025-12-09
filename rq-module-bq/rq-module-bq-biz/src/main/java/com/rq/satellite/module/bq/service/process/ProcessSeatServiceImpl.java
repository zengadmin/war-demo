package com.rq.satellite.module.bq.service.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.process.vo.push.SeatOnline;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessSeatDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessChessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessSeatChessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessSeatMapper;
import com.rq.satellite.module.bq.dal.mysql.scenario.ScenarioChessMapper;
import com.rq.satellite.module.bq.dal.mysql.scenario.ScenarioSeatChessMapper;
import com.rq.satellite.module.bq.enums.ProcessStateEnum;
import com.rq.satellite.module.bq.enums.WebsocketCodeEnum;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PROCESS_SEAT_NOT_EXISTS;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PROCESS_SEAT_USER_EXISTS;

/**
 * 推演进程席位 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
public class ProcessSeatServiceImpl implements ProcessSeatService {

    @Resource
    private ProcessSeatMapper processSeatMapper;

    @Resource
    private ProcessMapper processMapper;

    @Resource
    private DeductionService deductionService;

    @Resource
    private PushService pushService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProcessSeat(ProcessSeatSaveReqVO createReqVO) {
        // 校验该进程该用户是否重复加入
        Long count = processSeatMapper.selectCount(new LambdaQueryWrapperX<ProcessSeatDO>()
                .eq(ProcessSeatDO::getProcessId, createReqVO.getProcessId())
                .eq(ProcessSeatDO::getUserId, createReqVO.getUserId()));
        if (count > 0) {
            throw exception(PROCESS_SEAT_USER_EXISTS);
        }
        // 插入
        ProcessSeatDO processSeat = BeanUtils.toBean(createReqVO, ProcessSeatDO.class);
        processSeatMapper.insert(processSeat);
        // 返回
        return processSeat.getId();
    }

    @Override
    public void updateProcessSeat(ProcessSeatSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessSeatExists(updateReqVO.getId());
        // 校验该进程该用户是否重复加入
        Long count = processSeatMapper.selectCount(new LambdaQueryWrapperX<ProcessSeatDO>()
                .eq(ProcessSeatDO::getProcessId, updateReqVO.getProcessId())
                .eq(ProcessSeatDO::getUserId, updateReqVO.getUserId()));
        if (count > 0) {
            throw exception(PROCESS_SEAT_USER_EXISTS);
        }
        // 更新
        if (updateReqVO.getCampCode().equals("admin")) {
            List<ProcessSeatDO> list = processSeatMapper.selectList(new LambdaQueryWrapperX<ProcessSeatDO>()
                    .eq(ProcessSeatDO::getProcessId, updateReqVO.getProcessId())
                    .eq(ProcessSeatDO::getCampCode, "admin"));
            list.stream().forEach(processSeatDO -> {
                processSeatDO.setUserName(updateReqVO.getUserName());
                processSeatDO.setUserId(updateReqVO.getUserId());
                processSeatMapper.updateById(processSeatDO);
            });
        } else {
            ProcessSeatDO updateObj = BeanUtils.toBean(updateReqVO, ProcessSeatDO.class);
            processSeatMapper.updateById(updateObj);
        }
        autoStartDeduce(updateReqVO.getProcessId());
    }

    @Override
    public void deleteProcessSeat(Long id) {
        // 校验存在
        validateProcessSeatExists(id);
        // 删除
        processSeatMapper.deleteById(id);
    }

    private void validateProcessSeatExists(Long id) {
        if (processSeatMapper.selectById(id) == null) {
            throw exception(PROCESS_SEAT_NOT_EXISTS);
        }
    }

    @Override
    public ProcessSeatDO getProcessSeat(Long id) {
        return processSeatMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessSeatDO> getProcessSeatPage(ProcessSeatPageReqVO pageReqVO) {
        return processSeatMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProcessSeatDO> getProcessSeatList(ProcessSeatPageReqVO pageReqVO) {
        return processSeatMapper.selectList(pageReqVO);
    }

    @Override
    public List<Long> getProcessSeatIdList(Long processId) {
        return processSeatMapper.selectListByProcessId(processId).stream().map(ProcessSeatDO::getId).collect(Collectors.toList());
    }

    @Override
    public void joinSeat(Long seatId, Long processId) {
        ProcessSeatDO processSeatDO = getProcessSeat(seatId);
        PushDTO pushDTO = new PushDTO();
        pushDTO.setProcessId(processId);
        pushDTO.setPushCode(WebsocketCodeEnum.SEAT_ONLINE.getCode());
        SeatOnline seatOnline = new SeatOnline();
        seatOnline.setSeatId(seatId);
        seatOnline.setUserName(processSeatDO.getUserName());
        seatOnline.setUserId(processSeatDO.getUserId());
        seatOnline.setIfOnline(true);
        pushDTO.setPushData(seatOnline);
        pushService.pushData(pushDTO);
    }

    private void autoStartDeduce(Long processId) {

        ProcessDO processDO = processMapper.selectById(processId);
        if (processDO.getProcessState().equals(ProcessStateEnum.NEW.getCode())) {
            //人齐自动开始推演
            Long num = processSeatMapper.selectUserNullByProcessId(processId);
            if (num == null || num == 0) {
                System.out.println("========席位都加入后，自动开始推演=========");
                deductionService.start(processId);
            }
        }
    }
}