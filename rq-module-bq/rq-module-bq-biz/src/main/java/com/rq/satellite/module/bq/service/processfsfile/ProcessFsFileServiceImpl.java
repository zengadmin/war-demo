package com.rq.satellite.module.bq.service.processfsfile;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFilePageReqVO;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFileRespVO;
import com.rq.satellite.module.bq.controller.admin.processfsfile.vo.ProcessFsFileSaveReqVO;
import com.rq.satellite.module.bq.controller.admin.scenario.vo.fs.FileItemVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessDO;
import com.rq.satellite.module.bq.dal.dataobject.processfsfile.ProcessFsFileDO;
import com.rq.satellite.module.bq.dal.mysql.process.ProcessMapper;
import com.rq.satellite.module.bq.dal.mysql.processfsfile.ProcessFsFileMapper;
import com.rq.satellite.module.bq.enums.DeductionTypeEnum;
import com.rq.satellite.module.bq.enums.ErrorCodeConstants;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PROCESS_FS_FILE_NOT_EXISTS;

/**
 * 进程fs文件 Service 实现类
 *
 * @author bq科技
 */
@Service
@Validated
public class ProcessFsFileServiceImpl implements ProcessFsFileService {

    @Resource
    private ProcessFsFileMapper processFsFileMapper;
    @Resource
    private ProcessMapper processMapper;

    @Override
    public Long createProcessFsFile(ProcessFsFileSaveReqVO createReqVO) {
        // 插入
        ProcessFsFileDO processFsFile = BeanUtils.toBean(createReqVO, ProcessFsFileDO.class);
        processFsFileMapper.insert(processFsFile);
        // 返回
        return processFsFile.getId();
    }

    @Override
    public void updateProcessFsFile(ProcessFsFileSaveReqVO updateReqVO) {
        // 校验存在
        validateProcessFsFileExists(updateReqVO.getId());
        // 更新
        ProcessFsFileDO updateObj = BeanUtils.toBean(updateReqVO, ProcessFsFileDO.class);
        processFsFileMapper.updateById(updateObj);
    }

    @Override
    public void deleteProcessFsFile(Long id) {
        // 校验存在
        validateProcessFsFileExists(id);
        // 删除
        processFsFileMapper.deleteById(id);
    }

    private void validateProcessFsFileExists(Long id) {
        if (processFsFileMapper.selectById(id) == null) {
            throw exception(PROCESS_FS_FILE_NOT_EXISTS);
        }
    }

    @Override
    public ProcessFsFileDO getProcessFsFile(Long id) {
        return processFsFileMapper.selectById(id);
    }

    @Override
    public PageResult<ProcessFsFileDO> getProcessFsFilePage(ProcessFsFilePageReqVO pageReqVO) {
        return processFsFileMapper.selectPage(pageReqVO);
    }

    @Override
    public ProcessFsFileRespVO getFileInfoByProcessId(Long processId) {
        List<ProcessFsFileDO> list = processFsFileMapper.selectIdAndHourAndMapTypeByProcessId(processId);
        ProcessFsFileRespVO res = new ProcessFsFileRespVO();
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

    @Override
    public void updateFsData(Long processId, String facilityLossHexId, String zyEquipmentPoint) {
        //实现ZS根据泄露六角格ID,修正fs数据的逻辑
        List<ProcessFsFileDO> list = processFsFileMapper.selectByProcessId(processId);
        if (!list.isEmpty()) {
            List<ProcessFsFileDO> zsList = list.stream()
                    .filter(item -> DeductionTypeEnum.ZS.getCode().equals(item.getMapType()))
                    .collect(Collectors.toList());
            zsList.forEach(item -> {
                Map<String, Double> fsData = new HashMap<>();
                item.getFsData().forEach((key, data) -> {
                    fsData.put(addSegmentedStrings(facilityLossHexId, key), data);
                });
                item.setFsData(fsData);
            });
            processFsFileMapper.updateBatch(zsList);
            // 实现ZY根据泄露六角格ID,修正fs数据的逻辑
            // 需要根据想定管理设置的设备点（六角格），修正fs数据
            if (null != zyEquipmentPoint) {
                List<ProcessFsFileDO> zyList = list.stream()
                        .filter(item -> DeductionTypeEnum.ZY.getCode().equals(item.getMapType()))
                        .collect(Collectors.toList());
                zyList.forEach(item -> {
                    Map<String, Double> fsData = new HashMap<>();
                    item.getFsData().forEach((key, data) -> {
                        fsData.put(addSegmentedStrings(zyEquipmentPoint, key), data);
                    });
                    item.setFsData(fsData);
                });
                processFsFileMapper.updateBatch(zyList);
            }
        }


    }

    /**
     * 6位数字字符串分割（前3后3）相加，返回6位结果字符串
     * @param str1 6位数字字符串（如"010008"）
     * @param str2 6位数字字符串（如"001001"）
     * @return 6位结果字符串（不足补前导零）
     * @throws IllegalArgumentException 输入非6位纯数字时抛异常
     */
    public static String addSegmentedStrings(String str1, String str2) {
        // 1. 输入校验：非空、6位、纯数字
        validateInput(str1);
        validateInput(str2);

        // 2. 分割为前3位、后3位
        String prefix1 = str1.substring(0, 3); // 010008 → 010
        String suffix1 = str1.substring(3);    // 010008 → 008
        String prefix2 = str2.substring(0, 3); // 001001 → 001
        String suffix2 = str2.substring(3);    // 001001 → 001

        // 3. 字符串转数字（自动忽略前导零）
        int pre1 = Integer.parseInt(prefix1);
        int pre2 = Integer.parseInt(prefix2);
        int suf1 = Integer.parseInt(suffix1);
        int suf2 = Integer.parseInt(suffix2);

        // 4. 后3位相加，计算进位
        int sumSuffix = suf1 + suf2;
        int carry = sumSuffix / 1000; // 后3位和≥1000时进位（如999+2=1000 → 进位1）
        int finalSuffix = sumSuffix % 1000; // 后3位最终值（取模保留后3位）

        // 5. 前3位相加（加上后3位的进位）
        int sumPrefix = pre1 + pre2 + carry;
        // 处理前3位超过999的情况：若需严格6位，此处可截断/抛异常（按需选择）
        int finalPrefix = sumPrefix % 1000; // 截断超出3位的部分（如1001→1）
        // 若需抛异常提示超出范围，可替换为：
        // if (sumPrefix > 999) throw new ArithmeticException("前3位相加结果超出3位，无法拼接为6位字符串");

        // 6. 补前导零到3位，拼接成6位结果
        String prefixStr = String.format("%03d", finalPrefix); // 11 → 011
        String suffixStr = String.format("%03d", finalSuffix); // 9 → 009
        return prefixStr + suffixStr;
    }

    /**
     * 校验输入是否为6位纯数字字符串
     */
    private static void validateInput(String str) {
        if (str == null) {
            throw new IllegalArgumentException("输入字符串不能为空");
        }
        if (str.length() != 6) {
            throw new IllegalArgumentException("输入必须是6位字符串，当前长度：" + str.length());
        }
        if (!str.matches("\\d{6}")) {
            throw new IllegalArgumentException("输入必须是6位纯数字字符串，当前值：" + str);
        }
    }

    @Override
    public ProcessFsFileDO getHisProcessFsFile(Long processId, String mapType, Integer roundNumber) {
        ProcessDO processDO = processMapper.selectById(processId);
        if (processDO == null) {
            throw exception(ErrorCodeConstants.PROCESS_NOT_EXISTS);
        }
        if (DeductionTypeEnum.ZY.getCode().equals(mapType)) {
            roundNumber = roundNumber * 5;
        }

        Integer facilityLossStartRound = processDO.getFacilityLossStartRound();
        if (facilityLossStartRound == null || roundNumber < facilityLossStartRound) {
            return new ProcessFsFileDO();
        }
        //回合数差值需要加+1，因为包含当前回合数
        double hour = ((roundNumber - facilityLossStartRound) + 1)* 6 / 60.0;
        int hourInt = (int) Math.ceil(hour);
        return processFsFileMapper.selectByProcessIdAndMapTypeAndHour(processDO.getId(), mapType, hourInt * 1.0);
    }
}