package com.rq.satellite.module.bq.service.chessorganize;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.lang.tree.TreeNodeConfig;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.IdUtil;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizePageReqVO;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeRelationTreeVO;
import com.rq.satellite.module.bq.controller.admin.chessorganize.vo.ChessOrganizeSaveReqVO;
import com.rq.satellite.module.bq.dal.dataobject.chessorganize.ChessOrganizeDO;
import com.rq.satellite.module.bq.dal.dataobject.chessorganize.ChessOrganizeRelationDO;
import com.rq.satellite.module.bq.dal.mysql.chessorganize.ChessOrganizeMapper;
import com.rq.satellite.module.bq.dal.mysql.chessorganize.ChessOrganizeRelationMapper;
import com.rq.satellite.module.bq.enums.ChessTemplateConstants;
import com.rq.satellite.module.bq.service.chesstemplate.ChessTemplateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.*;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.CHESS_ORGANIZE_NOT_EXISTS;

/**
 * 棋子编程 Service 实现类
 *
 * @author 睿淇科技
 */
@Service
@Validated
public class ChessOrganizeServiceImpl implements ChessOrganizeService {

    @Resource
    private ChessOrganizeMapper chessOrganizeMapper;
    @Resource
    private ChessOrganizeRelationMapper chessOrganizeRelationMapper;
    @Resource
    private ChessTemplateService chessTemplateService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createChessOrganize(ChessOrganizeSaveReqVO createReqVO) {
        // 插入
        ChessOrganizeDO chessOrganize = BeanUtils.toBean(createReqVO, ChessOrganizeDO.class);
        chessOrganizeMapper.insert(chessOrganize);

        // 将树形结构转换为扁平结构
        List<ChessOrganizeRelationDO> list = flattenOrganizeTree(createReqVO.getChessOrganize(), chessOrganize.getId(), chessOrganize.getChessOrganizeType());

        chessOrganizeRelationMapper.insertBatch(list);

        // 返回
        return chessOrganize.getId();
    }

    /**
     * 将 OrganizeTree 树形结构转换为扁平结构
     *
     * @param treeList 树形结构列表
     * @return 扁平化的 ChessOrganizeRelationDO 列表
     */
    private List<ChessOrganizeRelationDO> flattenOrganizeTree(List<ChessOrganizeSaveReqVO.OrganizeTree> treeList, Long chessOrganizeId, Integer chessOrganizeType) {
        List<ChessOrganizeRelationDO> result = new ArrayList<>();
        if (treeList != null) {
            for (ChessOrganizeSaveReqVO.OrganizeTree node : treeList) {
                flattenNode(node, result, "0", 0, chessOrganizeId, chessOrganizeType);
            }
        }
        return result;
    }

    /**
     * 递归扁平化单个节点
     *
     * @param node     当前节点
     * @param result   结果列表
     * @param parentId 父节点ID
     * @param level    当前层级
     */
    private void flattenNode(ChessOrganizeSaveReqVO.OrganizeTree node, List<ChessOrganizeRelationDO> result,
                             String parentId, int level, Long chessOrganizeId, int chessOrganizeType) {
        if (node == null) return;

        // 创建 ChessOrganizeRelationDO 对象
        ChessOrganizeRelationDO relation = new ChessOrganizeRelationDO();
        relation.setChessId(node.getChessId());
        String key = node.getChessId() +"";
        relation.setTreeId(key);
        relation.setChessOrganizeId(chessOrganizeId);
        if (node.getType() != null) {
            relation.setType(Integer.valueOf(node.getType()));
        } else {
            relation.setType(1);// 1 棋子
        }
        relation.setChessName(node.getLabel());
        relation.setParentId(parentId);
        relation.setChessOrganizeType(chessOrganizeType);
//        relation.setCountryId(countryId);

        // 添加到结果列表
        result.add(relation);

        // 递归处理子节点
        if (node.getChildren() != null) {
            for (ChessOrganizeSaveReqVO.OrganizeTree child : node.getChildren()) {
                flattenNode(child, result, key, level + 1, chessOrganizeId, chessOrganizeType);
            }
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChessOrganize(ChessOrganizeSaveReqVO updateReqVO) {
        // 校验存在
        validateChessOrganizeExists(updateReqVO.getId());
        // 更新
        ChessOrganizeDO updateObj = BeanUtils.toBean(updateReqVO, ChessOrganizeDO.class);
        chessOrganizeMapper.updateById(updateObj);
        chessOrganizeRelationMapper.deleteByChessOrganizeId(updateReqVO.getId());
        // 将树形结构转换为扁平结构
        List<ChessOrganizeRelationDO> list = flattenOrganizeTree(updateReqVO.getChessOrganize(), updateReqVO.getId(), updateReqVO.getChessOrganizeType());

        chessOrganizeRelationMapper.insertBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChessOrganize(Long id) {
        // 校验存在
        validateChessOrganizeExists(id);
        // 删除
        chessOrganizeMapper.deleteById(id);
        chessOrganizeRelationMapper.deleteByChessOrganizeId(id);
    }

    private void validateChessOrganizeExists(Long id) {
        if (chessOrganizeMapper.selectById(id) == null) {
            throw exception(CHESS_ORGANIZE_NOT_EXISTS);
        }
    }

    @Override
    public ChessOrganizeDO getChessOrganize(Long id) {
        return chessOrganizeMapper.selectById(id);
    }

    @Override
    public PageResult<ChessOrganizeDO> getChessOrganizePage(ChessOrganizePageReqVO pageReqVO) {
        return chessOrganizeMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ChessOrganizeDO> getChessOrganizeList(ChessOrganizePageReqVO pageReqVO) {
        return chessOrganizeMapper.selectList(pageReqVO);
    }

    @Override
    public List<Tree<String>> getChessOrganizeTree(Long chessOrganizeId) {
        List<ChessOrganizeRelationDO> list = chessOrganizeRelationMapper.selectList(new LambdaQueryWrapperX<ChessOrganizeRelationDO>().eq(ChessOrganizeRelationDO::getChessOrganizeId, chessOrganizeId));
        // 转成 tree 结构
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setNameKey("label");
        treeNodeConfig.setIdKey("treeId");

        List<Tree<String>> build = TreeUtil.build(list, "0", treeNodeConfig, (node, treeNode) -> {
            treeNode.setId(node.getTreeId());
            treeNode.setParentId(node.getParentId());
            treeNode.setName(node.getChessName());
            // 添加额外属性
            treeNode.putExtra("chessId", node.getChessId());
            treeNode.putExtra("id", node.getId());
            treeNode.putExtra("type", node.getType());
            treeNode.putExtra("countryId", node.getCountryId());
        });
        return build;
    }

    @Override
    public List<Tree<String>> getChessOrganizeTreeExtra(Long chessOrganizeId) {
        List<ChessOrganizeRelationTreeVO> list = chessOrganizeRelationMapper.listExtra(chessOrganizeId);

        // 转成 tree 结构
        TreeNodeConfig treeNodeConfig = new TreeNodeConfig();
        treeNodeConfig.setNameKey("label");
        treeNodeConfig.setIdKey("treeId");

        Map<String, Map<String, String>> chessNamePropsMap = new LinkedHashMap<>();

        return TreeUtil.build(list, "0", treeNodeConfig, (node, treeNode) -> {
            List<Map<String, Object>> chessPropsList = node.getChessProps();
            Map<String, Object> chessProps = new LinkedHashMap<>();
            if (chessPropsList != null) {
                for (Map<String, Object> chessProp : chessPropsList) {
                    chessProps.put(chessProp.get(ChessTemplateConstants.CHESS_ATTR_CODE).toString(),
                            chessProp.get(ChessTemplateConstants.CHESS_ATTR_DATA));
                }
            }

            treeNode.setId(node.getTreeId());
            treeNode.setParentId(node.getParentId());
            treeNode.setName(node.getChessName());
            // 添加额外属性
            treeNode.putExtra("chessId", node.getChessId());
            treeNode.putExtra("id", node.getId());
            treeNode.putExtra("type", node.getType());
            treeNode.putExtra("chessProps", chessProps);
            treeNode.putExtra("chessModelCode", node.getChessModelCode());
            Map<String, Object> chessNameProps = new HashMap<>();

            if (!chessProps.isEmpty()) {
                Map<String, String> map = chessNamePropsMap.get(node.getChessModelCode());
                if (map == null) {
                    map = chessTemplateService.getAttributeNameMap(node.getChessModelCode());
                    chessNamePropsMap.put(node.getChessModelCode(), map);
                }
                Map<String, String> finalMap = map;
                chessProps.forEach((key, value) -> {
                    String nameKey = Optional.ofNullable(finalMap.get(key)).orElse(key);
                    chessNameProps.put(nameKey, value);
                });
            }
            treeNode.putExtra("chessNameProps", chessNameProps);


        });
    }
}