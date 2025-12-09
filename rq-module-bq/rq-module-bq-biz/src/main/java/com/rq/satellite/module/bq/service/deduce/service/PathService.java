package com.rq.satellite.module.bq.service.deduce.service;

import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.PathVO;

import java.util.List;

public interface PathService {
    PathVO findPath(MoveParamVO moveParamVO);

    List<String> findSimplePath(MoveParamVO moveParamVO);
}
