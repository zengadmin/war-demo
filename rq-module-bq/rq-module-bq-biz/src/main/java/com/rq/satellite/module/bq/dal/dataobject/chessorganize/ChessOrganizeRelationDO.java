package com.rq.satellite.module.bq.dal.dataobject.chessorganize;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import lombok.*;

/**
 * 棋子编程关联 DO
 *
 * @author 睿淇科技
 */
@TableName("bd_chess_organize_relation")
@KeySequence("bd_chess_organize_relation_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChessOrganizeRelationDO extends BaseDO {

    /**
     * id
     */
    @TableId
    private Long id;
    /**
     * 用于构建父子关系的 key
     */
    private String treeId;
    /**
     * 棋子编程Id
     */
    private Long chessOrganizeId;
    /**
     * 棋子编成类型
     */
    private Integer chessOrganizeType;
    /**
     * 类型（1：棋子 2：设施）
     */
    private Integer type;
    /**
     * 父id（c_chess_organize_relation表 key）
     */
    private String parentId;
    /**
     * 棋子id
     */
    private Long chessId;
    /**
     * 棋子名称
     */
    private String chessName;
    /**
     * 配属棋子id
     */
    private String attachChessId;
    /**
     * 国家Id
     */
    private Integer countryId;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 数据版本
     */
    private Integer ver;

}