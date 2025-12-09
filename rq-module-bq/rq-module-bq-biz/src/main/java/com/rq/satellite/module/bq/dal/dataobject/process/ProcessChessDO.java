package com.rq.satellite.module.bq.dal.dataobject.process;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.rq.satellite.framework.mybatis.core.dataobject.BaseDO;
import com.rq.satellite.module.bq.controller.admin.chess.vo.ChessEntityVO;
import com.sun.xml.bind.v2.TODO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.util.Map;

/**
 * 推演进程棋子 DO
 *
 * @author bq科技
 */
@TableName(value = "bd_process_chess", autoResultMap = true)
@KeySequence("bd_process_chess_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcessChessDO extends BaseDO  {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 作战级别，zs和zy
     * <p>
     * 枚举 {@link TODO bq_zs_zy 对应的类}
     */
    private String mapType;
    /**
     * 进程Id
     */
    private Long processId;
    /**
     * 进程席位 id
     */
    private Long processSeatId;
    /**
     * 推演方
     */
    private String campCode;
    /**
     * 国家Id
     */
    private Integer countryId;
    /**
     * 棋子生成的Id
     * <h3 style="color:red">注意推演的指令不要用这个chessId，请使用id</h3>
     */
    private Long chessId;

    /**
     * 棋子名称
     */
    private String chessName;
    /**
     * 棋子模板 id
     */
    private Long chessTemplateId;
    /**
     * 棋子属性 json【原始数据】
     */
    private String chessJson;
    /**
     * 树 id
     */
    private String treeId;
    /**
     * 树父id
     */
    private String treeParentId;
    /**
     * 单位类型（海 陆 天 空）
     */
    private String unitType;
    /**
     * 剪影图片
     */
    private String attachment;
    /**
     * 父节点ID
     */
    private Long parentId;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 级别
     */
    private Integer lv;
    /**
     * 经度
     */
    private String lon;
    /**
     * 纬度
     */
    private String lat;
    /**
     * 高
     */
    private String z;
    /**
     * 是否部署（0：图外棋子，1：图上棋子）
     */
    private Integer isDeploy;
    /**
     * 棋子来源
     */
    private Integer source;
    /**
     * 关联指令ID 逗号分隔
     */
    private String commandIds;
    /**
     * 棋子类型
     */
    private String chessType;
    /**
     * 棋子实时属性
     */
    @TableField(value = "data", typeHandler = JacksonTypeHandler.class)
    private ChessEntityVO data;
    /**
     * 操作人Id
     */
    private Integer opId;
    /**
     * 棋子状态 未行动
     */
    private String status;
    /**
     * 数据版本
     */
    private Integer ver;
    /**
     * 作战类别
     */
    private String fightType;
    /**
     * 六角格id
     */
    private String hexId;
    /**
     * 六角格属性
     */
    @TableField(value = "hex_data", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> hexData;
    /**
     * 图片地址
     */
    private String picUrl;
    /**
     * 压制状态 0未压制  1压制
     */
    private Integer specialStatus;
    /**
     * 死亡状态 0未死亡 1死亡
     */
    private Integer deathStatus ;
    /**
     * 远程炮兵打击回合编号
     */
    private Integer rangeRoundNumber;
    /**
     * 轰炸回合编号
     */
    private Integer bombingRoundNumber;

}