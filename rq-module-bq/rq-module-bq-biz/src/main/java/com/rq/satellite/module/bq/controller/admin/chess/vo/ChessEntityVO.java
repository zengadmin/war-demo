package com.rq.satellite.module.bq.controller.admin.chess.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Schema(description = "棋子属性")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChessEntityVO implements Serializable {
    private static final long serialVersionUID = 1L;
    //公共属性
    // ProcessChessDO的主键id
    @Schema(description = "id")
    private Long id;

    @Schema(description = "棋子大类modelCode", example = "zs_unit")
    private String modelCode;

    @Schema(description = "棋子小类smallType", example = "步兵")
    private String type;

    @Schema(description = "棋子名", example = "zs-步兵")
    private String name;

    @Schema(description = "棋子级别", example = "组/排/班/")
    private String chessRank;

    @Schema(description = "机动力", example = "1")
    private Integer motionForce;

    @Schema(description = "最大等级", example = "10")
    private Integer maxLevel;

    @Schema(description = "现有等级", example = "5")
    private Float currentLevel;

    @Schema(description = "装甲等级", example = "复合4/重型3/中型2/轻型1/无0")
    private String armorLevel;

    @Schema(description = "防护程度", example = "无防护/轻型防护/重型防护")
    private String protectDegree;

    @Schema(description = "SZ程度", example = "1")
    private Double szDegree;

    @Schema(description = "士气等级", example = "1")
    private Integer moraleLevel;

    @Schema(description = "常规图片", example = "1,png")
    private String picture;

    @Schema(description = "棋子3D模型", example = "2.glb")
    private String model3d;


    // ZY单位 sart
    @Schema(description = "直瞄攻击力", example = "1")
    private Integer directAttackForce;
    @Schema(description = "直瞄攻击范围", example = "1")
    private Integer directAttackRange;
    @Schema(description = "间瞄力", example = "1")
    private Integer indirectAttackForce;
    @Schema(description = "间瞄射击范围", example = "1")
    private Integer indirectShootRange;
    @Schema(description = "防空值", example = "1")
    private Integer airDefenseVal;
    @Schema(description = "防空范围", example = "1")
    private Integer airDefenseRange;
    @Schema(description = "攻击力", example = "1")
    private Integer attackPower;
    // ZY单位 end

    //zs步兵 start
    @Schema(description = "轻武器射击值", example = "1")
    private Integer lightWeaponShootVal;
    @Schema(description = "轻武器射击范围", example = "1")
    private Integer lightWeaponShootRange;
    @Schema(description = "重武器射击值", example = "1")
    private Integer heavyWeaponShootVal;
    @Schema(description = "重武器射击范围", example = "1")
    private Integer heavyWeaponShootRange;
    @Schema(description = "突击值", example = "1")
    private Integer assaultVal;
    //zs步兵 end

    //zs炮兵 start
    @Schema(description = "火炮类型", example = "迫击/榴弹")
    private String  artilleryType;
    @Schema(description = "口径", example = "轻型/中型/重型")
    private String artilleryCaliber;
    //zs炮兵 end

}
