package com.rq.satellite.module.bq.service.modelattribute;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.ModelAttributePageReqVO;
import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.ModelAttributeRespVO;
import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.ModelAttributeSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.modelattribute.ModelAttributeDO;
import com.rq.satellite.module.bq.dal.dataobject.modelattributegroup.ModelAttributeGroupDO;
import com.rq.satellite.module.bq.dal.mysql.modelattribute.ModelAttributeMapper;
import com.rq.satellite.module.bq.dal.mysql.modelattributegroup.ModelAttributeGroupMapper;
import com.rq.satellite.module.bq.enums.ChessTemplateConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.MODEL_ATTRIBUTE_NOT_EXISTS;

/**
 * 模型属性 Service 实现类
 *
 * @author admin
 */
@Service
@Validated
public class ModelAttributeServiceImpl implements ModelAttributeService {

    @Resource
    private ModelAttributeMapper modelAttributeMapper;
    @Resource
    private ModelAttributeGroupMapper modelAttributeGroupMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createModelAttribute(ModelAttributeSaveReqVO createReqVO) {
        // 插入
        ModelAttributeDO modelAttribute = BeanUtils.toBean(createReqVO, ModelAttributeDO.class);
        modelAttributeMapper.insert(modelAttribute);
        // 返回
        return modelAttribute.getId();
    }

    @Override
    public void updateModelAttribute(ModelAttributeSaveReqVO updateReqVO) {
        // 校验存在
        validateModelAttributeExists(updateReqVO.getId());
        // 更新
        ModelAttributeDO updateObj = BeanUtils.toBean(updateReqVO, ModelAttributeDO.class);
        modelAttributeMapper.updateById(updateObj);
    }

    @Override
    public void deleteModelAttribute(Long id) {
        // 校验存在
        validateModelAttributeExists(id);
        // 删除
        modelAttributeMapper.deleteById(id);
    }

    private void validateModelAttributeExists(Long id) {
        if (modelAttributeMapper.selectById(id) == null) {
            throw exception(MODEL_ATTRIBUTE_NOT_EXISTS);
        }
    }

    @Override
    public ModelAttributeDO getModelAttribute(Long id) {
        return modelAttributeMapper.selectById(id);
    }

    @Override
    public PageResult<ModelAttributeDO> getModelAttributePage(ModelAttributePageReqVO pageReqVO) {
        return modelAttributeMapper.selectPage(pageReqVO);
    }

    @Override
    public Map<String, List<ModelAttributeRespVO>> getAttributeByModelCode(String modelCode) {
        List<ModelAttributeDO> attribute = modelAttributeMapper.getAttributeByModelCode(modelCode);
        // 根据groupId分组
        Map<Integer, List<ModelAttributeDO>> groupedByGroupId = attribute.stream()
                .collect(Collectors.groupingBy(ModelAttributeDO::getGroupId));

        Map<String, List<ModelAttributeRespVO>> result = new LinkedHashMap<>();
        Map<Integer, String> groupNameMap = new HashMap<>();
        groupedByGroupId.forEach((groupId, groupAttributes) -> {
            String name;
            if (ChessTemplateConstants.DEFAULT_GROUP_ID.equals(groupId)) {
                name = ChessTemplateConstants.DEFAULT_GROUP;
            } else {
                name = groupNameMap.get(groupId);
                if (name == null) {
                    ModelAttributeGroupDO groupDO = modelAttributeGroupMapper.selectById(groupId);
                    if (groupDO == null) {
                        name = "分组" + groupId;
                    } else {
                        name = groupDO.getName();
                    }
                    groupNameMap.put(groupId, name);
                }
            }
            result.put(name, BeanUtils.toBean(groupAttributes, ModelAttributeRespVO.class));
        });
        return result;
    }
}