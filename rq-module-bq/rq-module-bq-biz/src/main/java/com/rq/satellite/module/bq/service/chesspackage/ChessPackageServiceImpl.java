package com.rq.satellite.module.bq.service.chesspackage;

import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackagePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackageRespVO;
import com.rq.satellite.module.bq.controller.admin.chesspackage.vo.ChessPackageSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chessorganize.ChessOrganizeRelationDO;
import com.rq.satellite.module.bq.dal.dataobject.chesspackage.ChessPackageDO;
import com.rq.satellite.module.bq.dal.mysql.chessorganize.ChessOrganizeMapper;
import com.rq.satellite.module.bq.dal.mysql.chessorganize.ChessOrganizeRelationMapper;
import com.rq.satellite.module.bq.dal.mysql.chesspackage.ChessPackageMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.CHESS_PACKAGE_CHESS_REAPEAT;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.CHESS_PACKAGE_NOT_EXISTS;

/**
 * 棋子包 Service 实现类
 *
 * @author 睿淇科技
 */
@Service
@Validated
public class ChessPackageServiceImpl implements ChessPackageService {

    @Resource
    private ChessPackageMapper chessPackageMapper;
    @Resource
    private ChessOrganizeMapper chessOrganizeMapper;
    @Resource
    private ChessOrganizeRelationMapper chessOrganizeRelationMapper;

    @Override
    public Long createChessPackage(ChessPackageSaveReqVO createReqVO) {
        // 校验每个棋子包中的棋子是唯一的
        checkChessDuplicates(createReqVO);
        // 插入
        ChessPackageDO chessPackage = BeanUtils.toBean(createReqVO, ChessPackageDO.class);
        chessPackageMapper.insert(chessPackage);
        // 返回
        return chessPackage.getId();
    }

    /**
     * 校验棋子包中的棋子是唯一的
     *
     * @param createReqVO
     * @return:
     */
    private void checkChessDuplicates(ChessPackageSaveReqVO createReqVO) {
        List<Long> chessOrganizeIdList = Arrays.asList(
                createReqVO.getRedOrganizeId(),
                createReqVO.getBlueOrganizeId(),
                createReqVO.getRedOutOrganizeId(),
                createReqVO.getBlueOutOrganizeId()
        );
        List<ChessOrganizeRelationDO> chessOrganizeRelationList = new ArrayList<>();
        chessOrganizeIdList.forEach(chessOrganizeId -> {
            chessOrganizeRelationList.addAll(chessOrganizeRelationMapper.selectListByChessOrganizeId(chessOrganizeId));
        });
        //如果chessId 有重复的，则校验失败
        boolean hasDuplicateChessId = chessOrganizeRelationList.stream()
                .collect(Collectors.groupingBy(ChessOrganizeRelationDO::getChessId))
                .values()
                .stream()
                .anyMatch(list -> list.size() > 1);
        if (hasDuplicateChessId) {
            throw exception(CHESS_PACKAGE_CHESS_REAPEAT);
        }
    }

    @Override
    public void updateChessPackage(ChessPackageSaveReqVO updateReqVO) {
        // 校验存在
        validateChessPackageExists(updateReqVO.getId());
        // 校验每个棋子包中的棋子是唯一的
        checkChessDuplicates(updateReqVO);
        // 更新
        ChessPackageDO updateObj = BeanUtils.toBean(updateReqVO, ChessPackageDO.class);
        chessPackageMapper.updateById(updateObj);
    }

    @Override
    public void deleteChessPackage(Long id) {
        // 校验存在
        validateChessPackageExists(id);
        // 删除
        chessPackageMapper.deleteById(id);
    }

    private void validateChessPackageExists(Long id) {
        if (chessPackageMapper.selectById(id) == null) {
            throw exception(CHESS_PACKAGE_NOT_EXISTS);
        }
    }

    @Override
    public ChessPackageRespVO getChessPackage(Long id) {
        ChessPackageDO chessPackage = chessPackageMapper.selectById(id);
        ChessPackageRespVO chessPackageRespVO = BeanUtils.toBean(chessPackage, ChessPackageRespVO.class);
//        String organizeIds = chessPackage.getOrganizeIds();
//        List<ChessOrganizeRespVO> chessOrganizeRespVOS = new ArrayList<>();
//        if (!organizeIds.isEmpty()) {
//            Arrays.stream(organizeIds.split(",")).forEach(organizeId -> {
//                ChessOrganizeDO chessOrganizeDO = chessOrganizeMapper.selectById(organizeId);
//                chessOrganizeRespVOS.add(BeanUtils.toBean(chessOrganizeDO, ChessOrganizeRespVO.class));
//            });
//        }
//        chessPackageRespVO.setChessOrganizeRespVOS(chessOrganizeRespVOS);
        return chessPackageRespVO;
    }

    @Override
    public PageResult<ChessPackageDO> getChessPackagePage(ChessPackagePageReqVO pageReqVO) {
        return chessPackageMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ChessPackageDO> listAll(String type) {
        return chessPackageMapper.listAll(type);
    }
}