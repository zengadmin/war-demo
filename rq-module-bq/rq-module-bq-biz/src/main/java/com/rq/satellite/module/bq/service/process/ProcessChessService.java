package com.rq.satellite.module.bq.service.process;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessPageReqVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessRespVO;
import com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 推演进程棋子 Service 接口
 *
 * @author bq科技
 */
public interface ProcessChessService {

    /**
     * 创建推演进程棋子
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createProcessChess(@Valid ProcessChessSaveReqVO createReqVO);

    /**
     * 更新推演进程棋子
     *
     * @param updateReqVO 更新信息
     */
    void updateProcessChess(@Valid ProcessChessSaveReqVO updateReqVO);

    /**
     * 删除推演进程棋子
     *
     * @param id 编号
     */
    void deleteProcessChess(Long id);

    /**
     * 获得推演进程棋子
     *
     * @param id 编号
     * @return 推演进程棋子
     */
    ProcessChessDO getProcessChess(Long id);

    /**
     * 获得推演进程棋子分页
     *
     * @param pageReqVO 分页查询
     * @return 推演进程棋子分页
     */
    PageResult<ProcessChessDO> getProcessChessPage(ProcessChessPageReqVO pageReqVO);

    List<ProcessChessDO> getProcessChessList(ProcessChessSaveReqVO processChessSaveReqVO);

    /**
     * 获取棋子属性
     * @param processId 进程id
     * @param processChessId process棋子id
     */
    ChessEntityVO getChessProps(Long processId, Long processChessId);

    /**
     * 更新棋子属性,注意id必须，只更新非null的属性
     */
    void updateChessProps(ChessEntityVO chessEntityVO);

    /**
     * 更新棋子当前等级
     */
    void updateChessLevel(Long processId,Long id, Float lossLevel);

    /**
     * 查询推演进程棋子
     */
    List<ProcessChessRespVO> getProcessChessListExtra(ProcessChessSaveReqVO processChessSaveReqVO);

    void updateProcessChessData(ProcessChessDO processChess);

    /**
     * 根据id查询推演进程棋子
     */
    List<ProcessChessDO> getProcessChessByIds(List<Long> chessIdList);


    /**
     * 根据id查询推演进程活着的棋子
     */
    List<ProcessChessDO> getAliveProcessChessByIds(List<Long> chessIdList);

    void updateProcessChessStatus(Long processId, String mapType);

    /**
     * 清理压制状态
     * @param processId
     * @param mapType
     */
    void clearSpecialStatus(Long processId, String mapType);

    void updateChessStatus(Long processId, Long id, String code);

    /**
     * 根据六角格查询存活的棋子
     */
    List<ProcessChessDO> getAliveChessByHexagon(Long processId,String campCode,String mapType, List<String> hexIdList);

    void updateAllChessMoraleLevel(Long processId, int moraleLevel);
}