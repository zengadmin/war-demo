package com.rq.satellite.module.bq.service.model;

import java.util.*;
import javax.validation.*;
import com.rq.satellite.module.bq.controller.admin.model.vo.*;
import com.rq.satellite.module.bq.dal.dataobject.model.ModelDO;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.pojo.PageParam;

/**
 * 模型信息 Service 接口
 *
 * @author 睿淇科技
 */
public interface ModelService {

    /**
     * 创建模型信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createModel(@Valid ModelSaveReqVO createReqVO);

    /**
     * 更新模型信息
     *
     * @param updateReqVO 更新信息
     */
    void updateModel(@Valid ModelSaveReqVO updateReqVO);

    /**
     * 删除模型信息
     *
     * @param id 编号
     */
    void deleteModel(Long id);

    /**
     * 获得模型信息
     *
     * @param id 编号
     * @return 模型信息
     */
    ModelDO getModel(Long id);

    /**
     * 获得模型信息分页
     *
     * @param pageReqVO 分页查询
     * @return 模型信息分页
     */
    PageResult<ModelDO> getModelPage(ModelPageReqVO pageReqVO);

    /**
     * 获得模型信息列表
     *
     * @param category 分类
     * @return 模型信息列表
     */
    List<ModelDO> getModelByCategory(String category);
}