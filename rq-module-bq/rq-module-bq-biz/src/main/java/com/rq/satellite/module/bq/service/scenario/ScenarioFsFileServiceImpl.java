package com.rq.satellite.module.bq.service.scenario;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.FileItemVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFilePageReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFileRespVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.ScenarioFsFileSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.scenario.ScenarioFsFileDO;
import com.rq.satellite.module.bq.dal.mysql.scenario.ScenarioMapper;
import com.rq.satellite.module.bq.dal.mysql.scenariofsfile.ScenarioFsFileMapper;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 想定fs文件 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
@Slf4j
public class ScenarioFsFileServiceImpl implements ScenarioFsFileService {

    @Value("${fs.base-file}")
    private String basePath;

    @Resource
    private ScenarioFsFileMapper scenarioFsFileMapper;

    @Override
    public ScenarioFsFileDO getScenarioFsFile(Long id) {
        return scenarioFsFileMapper.selectById(id);
    }

    @Override
    public PageResult<ScenarioFsFileDO> getScenarioFsFilePage(ScenarioFsFilePageReqVO pageReqVO) {
        return scenarioFsFileMapper.selectPage(pageReqVO);
    }

    @Override
    public ScenarioFsFileRespVO getFileInfoByScenarioId(Long scenarioId) {
        List<ScenarioFsFileDO> list = scenarioFsFileMapper.selectIdAndHourAndMapTypeByScenarioId(scenarioId);
        ScenarioFsFileRespVO res = new ScenarioFsFileRespVO();
        if (!list.isEmpty()) {
            List<FileItemVO> zsItemList = list.stream()
                    .filter(item -> DeductionTypeEnum.ZS.getCode().equals(item.getMapType()))
                    .map(item -> new FileItemVO().setMapType(item.getMapType())
                            .setId(item.getId()).setHour(item.getHour()))
                    .collect(Collectors.toList());
            List<FileItemVO> zyItemList = list.stream()
                    .filter(item -> DeductionTypeEnum.ZY.getCode().equals(item.getMapType()))
                    .map(item -> new FileItemVO().setMapType(item.getMapType())
                            .setId(item.getId()).setHour(item.getHour()))
                    .collect(Collectors.toList());
            res.setZsFileItemList(zsItemList).setZyFileItemList(zyItemList);

        }
        return res;
    }
}