package com.rq.satellite.module.bq.service.chesstemplate;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.ChessTemplatePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.ChessTemplateRespVO;
import com.rq.satellite.module.bq.controller.admin.chesstemplate.vo.ChessTemplateSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplate.ChessTemplateDO;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 棋子模板 Service 接口
 *
 * @author admin
 */
public interface ChessTemplateService {

    /**
     * 创建棋子模板
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createChessTemplate(@Valid ChessTemplateSaveReqVO createReqVO);

    /**
     * 更新棋子模板
     *
     * @param updateReqVO 更新信息
     */
    void updateChessTemplate(@Valid ChessTemplateSaveReqVO updateReqVO);

    /**
     * 删除棋子模板
     *
     * @param id 编号
     */
    void deleteChessTemplate(Long id);

    /**
     * 获得棋子模板
     *
     * @param id 编号
     * @return 棋子模板
     */
    ChessTemplateRespVO getChessTemplate(Long id);

    /**
     * 获得棋子模板分页
     *
     * @param pageReqVO 分页查询
     * @return 棋子模板分页
     */
    PageResult<ChessTemplateDO> getChessTemplatePage(ChessTemplatePageReqVO pageReqVO);

    /**
     * 获得棋子模板简单列表
     */
    List<ChessTemplateRespVO> getSimpleChessTemplate(ChessTemplateRespVO req);

    /**
     * 获取属性名称
     *
     * @param modelCode 模型编码
     * @return 属性名称
     */
    Map<String, String> getAttributeNameMap(String modelCode);
}