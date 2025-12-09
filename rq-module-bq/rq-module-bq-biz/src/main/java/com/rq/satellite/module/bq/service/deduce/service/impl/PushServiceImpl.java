package com.rq.satellite.module.bq.service.deduce.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.framework.common.enums.UserTypeEnum;
import com.rq.satellite.module.bq.controller.admin.process.vo.seat.ProcessSeatPageReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessSeatDO;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import com.rq.satellite.module.bq.enums.WebsocketCodeEnum;
import com.rq.satellite.module.bq.service.process.ProcessSeatService;
import com.rq.satellite.module.infra.api.websocket.WebSocketSenderApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PushServiceImpl implements PushService {

    @Resource
    private WebSocketSenderApi webSocketSenderApi;
    @Resource
    private ProcessSeatService processSeatService;

    public void push(PushDTO pushDTO) {
        if (ObjectUtil.isNotEmpty(pushDTO.getSeatIdListList())) {
            for (Long seatId : pushDTO.getSeatIdListList()) {
                if (ObjectUtil.isNotEmpty(seatId)) {
                    webSocketSenderApi.sendObject(UserTypeEnum.ADMIN.getValue(), seatId, pushDTO.getPushCode(), pushDTO.getPushData());
                }
            }
        }
    }

    @Override
    public void pushData(PushDTO pushDTO) {
        assert ObjectUtil.isNotEmpty(pushDTO.getProcessId());
        assert ObjectUtil.isNotEmpty(pushDTO.getPushData());
        assert ObjectUtil.isNotEmpty(pushDTO.getMapType());
        assert ObjectUtil.isNotEmpty(pushDTO.getCampCodeList());
        assert ObjectUtil.isNotEmpty(pushDTO.getPushCode());
        // 数据检查
        log.info("推送数据：{}", pushDTO);
        pushDTO.setSeatIdListList(this.getSeatIdList(pushDTO));
        this.push(pushDTO);
    }

    private List<Long> getSeatIdList(PushDTO pushDTO) {
        ProcessSeatPageReqVO reqVO = new ProcessSeatPageReqVO();
        reqVO.setMapType(pushDTO.getMapType());
        reqVO.setProcessId(pushDTO.getProcessId());
        if (ObjectUtil.isNotEmpty(pushDTO.getCampCodeList())) {
            reqVO.setCampCodeList(pushDTO.getCampCodeList());
        }
        List<ProcessSeatDO> list = processSeatService.getProcessSeatList(reqVO);
        return list.stream().map(ProcessSeatDO::getId).collect(Collectors.toList());
    }
}
