package com.rq.satellite.module.bq.service.modelattribute;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.ModelAttributePageReqVO;
import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.ModelAttributeRespVO;
import com.rq.satellite.module.bq.controller.admin.modelattribute.vo.ModelAttributeSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.modelattribute.ModelAttributeDO;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 模型属性 Service 接口
 *
 * @author admin
 */
public interface ModelAttributeService {

    /**
     * 创建模型属性
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createModelAttribute(@Valid ModelAttributeSaveReqVO createReqVO);

    /**
     * 更新模型属性
     *
     * @param updateReqVO 更新信息
     */
    void updateModelAttribute(@Valid ModelAttributeSaveReqVO updateReqVO);

    /**
     * 删除模型属性
     *
     * @param id 编号
     */
    void deleteModelAttribute(Long id);

    /**
     * 获得模型属性
     *
     * @param id 编号
     * @return 模型属性
     */
    ModelAttributeDO getModelAttribute(Long id);

    /**
     * 获得模型属性分页
     *
     * @param pageReqVO 分页查询
     * @return 模型属性分页
     */
    PageResult<ModelAttributeDO> getModelAttributePage(ModelAttributePageReqVO pageReqVO);

    /**
     * 获得模型属性列表
     *
     * @param modelCode 模型代码
     * @return 模型属性列表
     */
    Map<String, List<ModelAttributeRespVO>> getAttributeByModelCode(String modelCode);
}