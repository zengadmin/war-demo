package com.rq.satellite.module.bq.service.chesstemplate;

import cn.hutool.core.bean.BeanUtil;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.json.JsonUtils;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.bo.ChessTemplateAttr;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.ChessTemplatePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.ChessTemplateRespVO;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.ChessTemplateSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplate.ChessTemplateDO;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplatedata.ChessTemplateDataDO;
import com.rq.satellite.module.bq.dal.dataobject.modelattribute.ModelAttributeDO;
import com.rq.satellite.module.bq.dal.mysql.chesstemplate.ChessTemplateMapper;
import com.rq.satellite.module.bq.dal.mysql.chesstemplatedata.ChessTemplateDataMapper;
import com.rq.satellite.module.bq.dal.mysql.modelattribute.ModelAttributeMapper;
import com.rq.satellite.module.bq.enums.ChessTemplateConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.*;

/**
 * 棋子模板 Service 实现类
 *
 * @author admin
 */
@Service
@Validated
public class ChessTemplateServiceImpl implements ChessTemplateService {

    @Resource
    private ChessTemplateMapper chessTemplateMapper;


    @Resource
    private ChessTemplateDataMapper chessTemplateDataMapper;

    @Resource
    private ModelAttributeMapper modelAttributeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createChessTemplate(ChessTemplateSaveReqVO createReqVO) {
        Map<String, Object> attributes = createReqVO.getAttributes();
        checkAttributes(attributes);
        // 插入
        ChessTemplateDO chessTemplate = BeanUtils.toBean(createReqVO, ChessTemplateDO.class);
        chessTemplate.setName(attributes.get(ChessTemplateConstants.NAME).toString());
        if(attributes.get(ChessTemplateConstants.COUNTRY_ID)!=null){
            chessTemplate.setCountryId(Integer.parseInt(attributes.get(ChessTemplateConstants.COUNTRY_ID).toString()));
        }

        chessTemplateMapper.insert(chessTemplate);
        insertTemplateData(chessTemplate, attributes);
        // 返回
        return chessTemplate.getId();
    }

    private void checkAttributes(Map<String, Object> attributes) {
        Object name = attributes.get(ChessTemplateConstants.NAME);
        if (name == null) {
            throw exception(CHESS_TEMPLATE_FILED_NOT_EXISTS, "模板名称");
        }
//        Object countryId = attributes.get(ChessTemplateConstants.COUNTRY_ID);
//        if (countryId == null) {
//            throw exception(CHESS_TEMPLATE_FILED_NOT_EXISTS, "国家");
//        }
    }

    private void insertTemplateData(ChessTemplateDO chessTemplate, Map<String, Object> attributes) {
        List<ChessTemplateAttr> chessTemplateAttrs = getChessTemplateAttrs(chessTemplate, attributes);

        List<ChessTemplateDataDO> chessTemplateDataList = new ArrayList<>();
        ChessTemplateDataDO jsonDataAttr = new ChessTemplateDataDO();
        jsonDataAttr.setModelCode(chessTemplate.getModelCode()).setInstanceId(chessTemplate.getId())
                .setAttributeCode(ChessTemplateConstants.ATTRIBUTE_JSON_CODE)
                .setData(JsonUtils.toJsonPrettyString(chessTemplateAttrs));
        chessTemplateDataList.add(jsonDataAttr);
        ChessTemplateDataDO countryIdAttr = new ChessTemplateDataDO();
        Object countryId = attributes.get(ChessTemplateConstants.COUNTRY_ID);
        countryIdAttr.setModelCode(chessTemplate.getModelCode()).setInstanceId(chessTemplate.getId())
                .setAttributeCode(ChessTemplateConstants.COUNTRY_ID)
                .setData(countryId == null ? null : countryId.toString());
        chessTemplateDataList.add(countryIdAttr);
        ChessTemplateDataDO nameAttr = new ChessTemplateDataDO();
        nameAttr.setModelCode(chessTemplate.getModelCode()).setInstanceId(chessTemplate.getId())
                .setAttributeCode(ChessTemplateConstants.NAME)
                .setData(chessTemplate.getName());
        chessTemplateDataList.add(nameAttr);
        chessTemplateDataMapper.insertBatch(chessTemplateDataList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChessTemplate(ChessTemplateSaveReqVO updateReqVO) {
        Map<String, Object> attributes = updateReqVO.getAttributes();
        checkAttributes(attributes);
        // 校验存在
        ChessTemplateDO chessTemplateDO = validateChessTemplateExists(updateReqVO.getId());
        // 校验modelCode不能变更
        if (chessTemplateDO.getModelCode() != null && !chessTemplateDO.getModelCode().equals(updateReqVO.getModelCode())) {
            throw exception(CHESS_TEMPLATE_MODEL_CODE_CANT_CHANGE);
        }
        // 更新
        ChessTemplateDO updateObj = BeanUtils.toBean(updateReqVO, ChessTemplateDO.class);
        updateObj.setName(attributes.get(ChessTemplateConstants.NAME).toString());
        if(attributes.get(ChessTemplateConstants.COUNTRY_ID)!=null){
            updateObj.setCountryId(Integer.parseInt(attributes.get(ChessTemplateConstants.COUNTRY_ID).toString()));
        }
        // 不能修改模型code
        updateObj.setModelCode(null);
        chessTemplateMapper.updateById(updateObj);
        updateTemplateData(chessTemplateDO, updateReqVO.getAttributes());
    }

    private void updateTemplateData(ChessTemplateDO chessTemplate, Map<String, Object> attributes) {
        List<ChessTemplateAttr> chessTemplateAttrs = getChessTemplateAttrs(chessTemplate, attributes);
        ChessTemplateDataDO jsonDataAttr = new ChessTemplateDataDO();
        jsonDataAttr.setModelCode(chessTemplate.getModelCode()).setInstanceId(chessTemplate.getId())
                .setAttributeCode(ChessTemplateConstants.ATTRIBUTE_JSON_CODE)
                .setData(JsonUtils.toJsonPrettyString(chessTemplateAttrs));
        chessTemplateDataMapper.updateByInstanceIdAndAttributeCode(jsonDataAttr);
        ChessTemplateDataDO countryIdAttr = new ChessTemplateDataDO();
        Object countryId = attributes.get(ChessTemplateConstants.COUNTRY_ID);
        countryIdAttr.setModelCode(chessTemplate.getModelCode()).setInstanceId(chessTemplate.getId())
                .setAttributeCode(ChessTemplateConstants.COUNTRY_ID)
                .setData(countryId == null ? null : countryId.toString());
        chessTemplateDataMapper.updateByInstanceIdAndAttributeCode(countryIdAttr);
        ChessTemplateDataDO nameAttr = new ChessTemplateDataDO();
        String name = attributes.get(ChessTemplateConstants.NAME).toString();
        nameAttr.setModelCode(chessTemplate.getModelCode()).setInstanceId(chessTemplate.getId())
                .setAttributeCode(ChessTemplateConstants.NAME)
                .setData(name);
        chessTemplateDataMapper.updateByInstanceIdAndAttributeCode(nameAttr);
    }

    private static List<ChessTemplateAttr> getChessTemplateAttrs(ChessTemplateDO chessTemplate, Map<String, Object> attributes) {
        List<ChessTemplateAttr> chessTemplateAttrs = new ArrayList<>();
        attributes.forEach((key, value) -> {
            ChessTemplateAttr chessTemplateAttr = new ChessTemplateAttr();
            chessTemplateAttr.setAttributeCode(key);
            chessTemplateAttr.setData(value);
            chessTemplateAttr.setInstanceId(chessTemplate.getId());
            chessTemplateAttr.setModelCode(chessTemplate.getModelCode());
            chessTemplateAttrs.add(chessTemplateAttr);
        });
        return chessTemplateAttrs;
    }

    @Override
    public void deleteChessTemplate(Long id) {
        // 校验存在
        validateChessTemplateExists(id);
        // 删除
        chessTemplateMapper.deleteById(id);
    }

    private ChessTemplateDO validateChessTemplateExists(Long id) {
        ChessTemplateDO chessTemplateDO = chessTemplateMapper.selectById(id);
        if (chessTemplateDO == null) {
            throw exception(CHESS_TEMPLATE_NOT_EXISTS);
        }
        return chessTemplateDO;
    }

    @Override
    public ChessTemplateRespVO getChessTemplate(Long id) {
        ChessTemplateDO chessTemplateDO = chessTemplateMapper.selectById(id);
        ChessTemplateRespVO bean = BeanUtils.toBean(chessTemplateDO, ChessTemplateRespVO.class);
        ChessTemplateDataDO chessTemplateDataDO = chessTemplateDataMapper
                .selectByInstanceIdAndAttributeCode(chessTemplateDO.getId(), ChessTemplateConstants.ATTRIBUTE_JSON_CODE);
        String data = chessTemplateDataDO.getData();
        if (data != null && !data.isEmpty()) {
            List<ChessTemplateAttr> attrs = JsonUtils.parseArray(data, ChessTemplateAttr.class);
            // attrs转Map
            Map<String, Object> attrsMap = new HashMap<>();
            attrs.forEach(attr -> attrsMap.put(attr.getAttributeCode(), attr.getData()));
            bean.setAttributes(attrsMap);
        }
        return bean;
    }


    @Override
    public PageResult<ChessTemplateDO> getChessTemplatePage(ChessTemplatePageReqVO pageReqVO) {
        return chessTemplateMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ChessTemplateRespVO> getSimpleChessTemplate(ChessTemplateRespVO req) {
        return chessTemplateMapper.getSimpleChessTemplate(req);
    }

    @Override
    public Map<String, String> getAttributeNameMap(String modelCode) {
        List<ModelAttributeDO> list = modelAttributeMapper.selectList(ModelAttributeDO::getModelCode, modelCode);
        return list.stream().collect(Collectors.toMap(ModelAttributeDO::getCode, ModelAttributeDO::getName));
    }
}