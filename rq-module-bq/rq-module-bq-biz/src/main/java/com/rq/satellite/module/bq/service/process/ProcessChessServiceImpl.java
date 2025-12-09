package com.rq.satellite.module.bq.service.process;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.json.JsonUtils;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.bo.ChessTemplateAttr;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessChessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessMapper;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessSeatChessMapper;
import com.rq.satellite.module.bq.dal.mysql.scenario.ScenarioChessMapper;
import com.rq.satellite.module.bq.dal.mysql.scenario.ScenarioSeatChessMapper;
import com.rq.satellite.module.bq.service.chesstemplate.ChessTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PROCESS_CHESS_NOT_EXISTS;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PROCESS_ID_NOT_EXISTS;


/**
 * 推演进程棋子 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
@Slf4j
public class ProcessChessServiceImpl implements ProcessChessService {

    @Resource
    private ProcessChessMapper processChessMapper;
    @Resource
    private ProcessMapper processMapper;
    @Resource
    private ScenarioChessMapper scenarioChessMapper;
    @Resource
    private ScenarioSeatChessMapper scenarioSeatChessMapper;
    @Resource
    private ProcessSeatChessMapper processSeatChessMapper;
    @Resource
    private ChessTemplateService chessTemplateService;

    @Override
    public Long createProcessChess(ProcessChessSaveReqVO createReqVO) {
        // 插入
        ProcessChessDO processChess = BeanUtils.toBean(createReqVO, ProcessChessDO.class);
        processChessMapper.insert(processChess);

        // 返回
        return processChess.getId();
    }

    @Override
    @CacheEvict(value = "processChessProps", key = "#updateReqVO.id")
    public void updateProcessChess(ProcessChessSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessChessExists(updateReqVO.getId());
        // 更新
        ProcessChessDO updateObj = BeanUtils.toBean(updateReqVO, ProcessChessDO.class);
        processChessMapper.updateById(updateObj);
    }

    @Override
    @CacheEvict(value = "processChessProps", key = "#id")
    public void deleteProcessChess(Long id) {
        // 校验存在
        validateProcessChessExists(id);
        // 删除
        processChessMapper.deleteById(id);
    }

    private void validateProcessChessExists(Long id) {
        if (processChessMapper.selectById(id) == null) {
            throw exception(PROCESS_CHESS_NOT_EXISTS);
        }
    }

    @Override
    public ProcessChessDO getProcessChess(Long id) {
        return processChessMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessChessDO> getProcessChessPage(ProcessChessPageReqVO pageReqVO) {
        return processChessMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ProcessChessDO> getProcessChessList(ProcessChessSaveReqVO processChessSaveReqVO) {
        return processChessMapper.selectList(processChessSaveReqVO);
    }

    @Override
    public List<ProcessChessRespVO> getProcessChessListExtra(ProcessChessSaveReqVO processChessSaveReqVO) {
        List<ProcessChessDO> processChessDOS = processChessMapper.selectList(processChessSaveReqVO);
        List<ProcessChessRespVO> list = BeanUtil.copyToList(processChessDOS, ProcessChessRespVO.class);
        Map<String, Map<String, String>> chessNamePropsMap = new LinkedHashMap<>();
        for (ProcessChessRespVO chess : list) {
            ChessEntityVO data = Optional.ofNullable(chess.getData()).orElse(getChessEntityFromInitData(chess.getId(), chess.getChessJson()));
            Map<String, String> map = chessNamePropsMap.get(data.getModelCode());
            if (map == null) {
                map = chessTemplateService.getAttributeNameMap(data.getModelCode());
                chessNamePropsMap.put(data.getModelCode(), map);
            }
            Map<String, String> finalMap = map;
            Map<String, Object> chessProps = BeanUtil.beanToMap(data);
            Map<String, Object> chessNameProps = new HashMap<>();
            chessProps.forEach((key, value) -> {
                String nameKey = Optional.ofNullable(finalMap.get(key)).orElse(key);
                chessNameProps.put(nameKey, value);
            });
            chess.setChessNameProps(chessNameProps);
            chess.setChessJson(null);
        }
        return list;
    }

    @CacheEvict(value = "processChessProps", key = "#chessEntityVO.id")
    public void updateChessProps(ChessEntityVO chessEntityVO) {
        Long id = chessEntityVO.getId();
        if (id == null) {
            throw exception(PROCESS_ID_NOT_EXISTS);
        }
        ProcessChessDO processChessDO = processChessMapper.selectById(id);

        ChessEntityVO data = processChessDO.getData();
        if (data == null) {
            data = getChessEntityFromInitData(processChessDO);
        }
        // 将chessEntityVO覆盖到data，只有非null才覆盖
        CopyOptions copyOptions = CopyOptions.create()
                .setIgnoreNullValue(true)
                .setIgnoreProperties("modelCode", "picture", "model3d")
                .setIgnoreError(true);
        BeanUtil.copyProperties(chessEntityVO, data, copyOptions);

        ProcessChessDO record = new ProcessChessDO();
        record.setId(id).setData(data);
        processChessMapper.updateById(record);
    }

    @Override
    @CacheEvict(value = "processChessProps", key = "#id")
    public void updateChessLevel(Long processId, Long id, Float lossLevel) {
        if (lossLevel == null) {
            lossLevel = 0.0F;
        }
        ChessEntityVO chessEntityVO = getChessProps(processId, id);
        Float currentLevel = chessEntityVO.getCurrentLevel();
        Float level = Math.max(currentLevel - lossLevel, 0F);
        chessEntityVO.setCurrentLevel(level);
        updateChessProps(chessEntityVO);
    }


    @Override
    @Cacheable(value = "processChessProps", key = "#processChessId")
    public ChessEntityVO getChessProps(Long processId, Long processChessId) {
        ProcessChessDO processChess = processChessMapper.selectByProcessIdAndId(processId, processChessId);
        if (processChess == null) {
            throw exception(PROCESS_CHESS_NOT_EXISTS);
        }
        ChessEntityVO data = processChess.getData();
        if (data == null) {
            // 如果没数据则初始化
            ChessEntityVO vo = getChessEntityFromInitData(processChess);
            data = vo;
            ProcessChessDO record = new ProcessChessDO();
            record.setId(processChess.getId()).setData(vo);
            processChessMapper.updateById(record);
        }
        data.setId(processChess.getId());
        return data;
    }

    public static ChessEntityVO getChessEntityFromInitData(Long processChessId, String chessJson) {
        ChessEntityVO vo = new ChessEntityVO();
        vo.setId(processChessId);
        if (StrUtil.isNotBlank(chessJson)) {
            List<ChessTemplateAttr> attrs = JsonUtils.parseArray(chessJson, ChessTemplateAttr.class);
            // 通过反射组装ChessEntityVO
            for (ChessTemplateAttr attr : attrs) {
                setFieldValue(vo, attr.getAttributeCode(), attr.getData());
            }
            if (CollUtil.isNotEmpty(attrs)) {
                vo.setModelCode(attrs.get(0).getModelCode());
            }
        }
        return vo;
    }

    public static ChessEntityVO getChessEntityFromInitData(ProcessChessDO processChessDO) {
        return getChessEntityFromInitData(processChessDO.getId(), processChessDO.getChessJson());
    }

    private static void setFieldValue(ChessEntityVO vo, String fieldName, Object value) {
        try {
            Field field = ChessEntityVO.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            // 类型转换处理
            Object convertedValue = convertType(value, field.getType());
            field.set(vo, convertedValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            log.warn("设置字段失败: {}, value: {}", fieldName, value);
            log.error("setFieldValue", e);
        }
    }

    private static Object convertType(Object value, Class<?> targetType) {
        if (value == null) return null;

        String strValue = value.toString();
        try {
            if (targetType == String.class) {
                return strValue;
            } else if (targetType == Integer.class || targetType == int.class) {
                return Integer.parseInt(strValue);
            } else if (targetType == Long.class || targetType == long.class) {
                return Long.parseLong(strValue);
            } else if (targetType == Double.class || targetType == double.class) {
                return Double.parseDouble(strValue);
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                return Boolean.parseBoolean(strValue);
            } else if (targetType == Float.class || targetType == Float.class) {
                return Float.parseFloat(strValue);
            }

        } catch (NumberFormatException e) {
            System.out.println("类型转换失败: " + strValue + " to " + targetType);
        }

        return value;
    }

    @Override
    @CacheEvict(value = "processChessProps", key = "#processChess.id")
    public void updateProcessChessData(ProcessChessDO processChess) {
        processChessMapper.updateById(processChess);
    }

    @Override
    public List<ProcessChessDO> getProcessChessByIds(List<Long> chessIdList) {
        if (CollUtil.isEmpty(chessIdList)) {
            return new ArrayList<>();
        }
        return processChessMapper.getProcessChessByIds(chessIdList);
    }
    @Override
    public List<ProcessChessDO> getAliveProcessChessByIds(List<Long> chessIdList) {
        if (CollUtil.isEmpty(chessIdList)) {
            return new ArrayList<>();
        }
        return processChessMapper.getAliveProcessChessByIds(chessIdList);
    }

    @Override
    public void updateProcessChessStatus(Long processId, String mapType) {
        processChessMapper.updateProcessChessStatus(processId, mapType);
    }

    @Override
    public void clearSpecialStatus(Long processId, String mapType) {
//        List<ProcessChessDO> list = processChessMapper.selectList(new LambdaQueryWrapperX<ProcessChessDO>()
//                .eqIfPresent(ProcessChessDO::getProcessId, processId)
//                .eqIfPresent(ProcessChessDO::getMapType, mapType)
//                .eqIfPresent(ProcessChessDO::getSpecialStatus, 1)
//        );
//        if (list != null && !list.isEmpty()) {
//            List<ProcessChessDO> listNew = new ArrayList<>();
//            list.forEach(processChessDO -> {
//                listNew.add(new ProcessChessDO().setId(processChessDO.getId()).setSpecialStatus(0));
//            });
//            processChessMapper.updateById(listNew);
//        }
        processChessMapper.update(new ProcessChessDO().setSpecialStatus(0), new LambdaQueryWrapperX<ProcessChessDO>()
                .eq(ProcessChessDO::getProcessId, processId).eq(ProcessChessDO::getMapType, mapType)
                .eq(ProcessChessDO::getSpecialStatus, 1));
    }

    @Override
    public void updateChessStatus(Long processId, Long id, String code) {
        processChessMapper.updateChessStatus(processId, id, code);
    }

    @Override
    public List<ProcessChessDO> getAliveChessByHexagon(Long processId, String campCode, String mapType, List<String> hexIdList) {
        return processChessMapper.getAliveChessByHexagon(processId, campCode, mapType, hexIdList);

    }

    @Override
    @CacheEvict(value = "processChessProps", allEntries = true)
    public void updateAllChessMoraleLevel(Long processId, int moraleLevel) {
        processChessMapper.updateAllChessMoraleLevel(processId,moraleLevel);
    }
}