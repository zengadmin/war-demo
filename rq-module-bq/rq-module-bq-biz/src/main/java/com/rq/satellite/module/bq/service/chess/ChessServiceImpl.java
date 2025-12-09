package com.rq.satellite.module.bq.service.chess;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessRespVO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chess.ChessDO;
import com.rq.satellite.module.bq.dal.dataobject.chessdata.ChessDataDO;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplate.ChessTemplateDO;
import com.rq.satellite.module.bq.dal.dataobject.chesstemplatedata.ChessTemplateDataDO;
import com.rq.satellite.module.bq.dal.mysql.chess.ChessMapper;
import com.rq.satellite.module.bq.dal.mysql.chessdata.ChessDataMapper;
import com.rq.satellite.module.bq.dal.mysql.chesstemplate.ChessTemplateMapper;
import com.rq.satellite.module.bq.dal.mysql.chesstemplatedata.ChessTemplateDataMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.CHESS_NOT_EXISTS;

/**
 * 棋子 Service 实现类
 *
 * @author 睿淇科技
 */
@Service
@Validated
public class ChessServiceImpl implements ChessService {

    @Resource
    private ChessMapper chessMapper;
    @Resource
    private ChessDataMapper chessDataMapper;
    @Resource
    private ChessTemplateDataMapper chessTemplateDataMapper;
    @Resource
    private ChessTemplateMapper chessTemplateMapper;

    @Override
    public Long createChess(ChessSaveReqVO createReqVO) {
        // 插入
        ChessDO chess = BeanUtils.toBean(createReqVO, ChessDO.class);
        ChessTemplateDO chessTemplate = chessTemplateMapper.selectById(createReqVO.getChessTemplateId());
        chess.setModelCode(chessTemplate.getModelCode());
        chessMapper.insert(chess);
        //查询棋子模板数据
        List<ChessTemplateDataDO> chessTemplateDataDOS = chessTemplateDataMapper.selectByInstanceId(createReqVO.getChessTemplateId());
        //插入棋子属性数据
        chessTemplateDataDOS.stream().forEach(item -> {
//            ChessTemplateDataDO chessTemplateDataDO = BeanUtils.toBean(item, ChessTemplateDataDO.class);
//            chessTemplateDataDO.setInstanceId(chess.getId());
            item.setId(null);
            ChessDataDO chessDataDO = BeanUtils.toBean(item, ChessDataDO.class);
            chessDataDO.setInstanceId(chess.getId());
            chessDataMapper.insert(chessDataDO);
        });
        // 返回
        return chess.getId();
    }

    @Override
    public void updateChess(ChessSaveReqVO updateReqVO) {
        // 校验存在
        validateChessExists(updateReqVO.getId());
        // 更新
        ChessDO updateObj = BeanUtils.toBean(updateReqVO, ChessDO.class);
        chessMapper.updateById(updateObj);
    }

    @Override
    public void updateChessTemplate(ChessSaveReqVO updateReqVO) {
        // 校验存在
        validateChessExists(updateReqVO.getId());
        // 更新
        ChessDO updateObj = new ChessDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setChessTemplateId(updateReqVO.getChessTemplateId());
        ChessTemplateDO chessTemplate = chessTemplateMapper.selectById(updateReqVO.getChessTemplateId());
        updateObj.setModelCode(chessTemplate.getModelCode());
        if (updateReqVO.getChessTemplateId() != null) {
            //查询棋子旧数据数据
            List<ChessDataDO> chessDataDOS = chessDataMapper.selectByInstanceId(updateReqVO.getId());
            //查询棋子模板数据
            List<ChessTemplateDataDO> chessTemplateDataDOS = chessTemplateDataMapper.selectByInstanceId(updateReqVO.getChessTemplateId());
            //插入棋子属性数据
            chessTemplateDataDOS.stream().forEach(item -> {
                chessDataDOS.stream().forEach(item2 -> {
                    if (item2.getAttributeCode().equals(item.getAttributeCode())) {
                        item2.setData(item.getData());
                        chessDataMapper.updateById(item2);
                    }
                });
            });
        }
        chessMapper.updateById(updateObj);
    }

    @Override
    public void deleteChess(Long id) {
        // 校验存在
        validateChessExists(id);
        // 删除
        chessMapper.deleteById(id);
    }

    private void validateChessExists(Long id) {
        if (chessMapper.selectById(id) == null) {
            throw exception(CHESS_NOT_EXISTS);
        }
    }

    @Override
    public ChessRespVO getChess(Long id) {
        ChessDO chessDataDO = chessMapper.selectById(id);
        ChessRespVO chessRespVO = BeanUtils.toBean(chessDataDO, ChessRespVO.class);
        chessRespVO.setChessDataRespVOList(chessDataMapper.selectByInstanceId(id));
        return chessRespVO;
    }

    @Override
    public PageResult<ChessRespVO> getChessPage(ChessPageReqVO pageReqVO) {
        PageResult<ChessDO> pageResult = chessMapper.selectPage(pageReqVO);
        PageResult<ChessRespVO> pageResult1 = BeanUtils.toBean(pageResult, ChessRespVO.class);
        pageResult1.getList().stream().forEach(item -> {
            item.setChessDataRespVOList(chessDataMapper.selectByInstanceId(item.getId()));
        });
        return pageResult1;
    }

    @Override
    public List<ChessDO> getChessList(ChessPageReqVO pageReqVO) {
        return chessMapper.selectList(pageReqVO);
    }
}