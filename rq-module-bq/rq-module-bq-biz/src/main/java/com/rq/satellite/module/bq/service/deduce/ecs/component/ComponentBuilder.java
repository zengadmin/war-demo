package com.rq.satellite.module.bq.service.deduce.ecs.component;

import com.rq.satellite.module.bq.controller.admin.command.vo.AssaultParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 组件构建器，用于简化组件的创建过程
 */
@Slf4j
@Component
public class ComponentBuilder {
    
    @Autowired
    private ProcessChessService processChessService;
    
    /**
     * 为指定棋子构建位置组件
     */
    public PositionComponent buildPositionComponent(Long chessId) {
        try {
            ProcessChessDO chess = processChessService.getProcessChess(chessId);
            if (chess != null) {
                PositionComponent component = new PositionComponent();
                component.setHexId(chess.getHexId());
                component.setMapId(chess.getMapId());
                return component;
            }
        } catch (Exception e) {
            log.error("构建位置组件时出错，棋子ID: {}", chessId, e);
        }
        return new PositionComponent();
    }
    
    /**
     * 为移动参数构建移动组件
     */
    public MovementComponent buildMovementComponent(MoveParamVO param) {
        MovementComponent component = new MovementComponent();
        component.setPath(param.getPath());
        component.setEndHexagonList(param.getEndHexagonList());
        component.setDieFlag(Boolean.FALSE);
        // 机动力将在验证阶段设置
        return component;
    }
    
    /**
     * 为移动参数构建战斗组件
     */
    public CombatComponent buildCombatComponent(MoveParamVO param) {
        CombatComponent component = new CombatComponent();
        component.setMoveWeaponDTOList(param.getMoveWeaponDTOList());
        component.setDead(false);
        return component;
    }
    
    /**
     * 为突击参数构建突击组件
     */
    public AssaultComponent buildAssaultComponent(AssaultParamVO param) {
        AssaultComponent component = new AssaultComponent();
        component.setChessIdList(param.getChessIdList());
        component.setTargetHexId(param.getTargetHexId());
        component.setUuid(param.getUuid());
        component.setDeathChessIdList(param.getDeathChessIdList());
        component.setAttackChessNames(param.getAttackChessNames());
        component.setDefenseChessNames(param.getDefenseChessNames());
        component.setResult(param.getResult());
        component.setHandled(param.isHandled());
        component.setFacilityDamage(param.getFacilityDamage());
        component.setAttackType(param.getAttackType());
        component.setRetreatChess(param.getRetreatChess());
        return component;
    }
    
    /**
     * 为指定棋子构建状态组件
     */
    public StatusComponent buildStatusComponent(Long chessId) {
        StatusComponent component = new StatusComponent();
        try {
            ProcessChessDO chess = processChessService.getProcessChess(chessId);
            if (chess != null) {
                // 根据棋子当前状态设置组件状态
                // 这里可以根据实际需求进行设置
            }
        } catch (Exception e) {
            log.error("构建状态组件时出错，棋子ID: {}", chessId, e);
        }
        return component;
    }
    
    /**
     * 为指定棋子构建所有相关组件 (移动命令)
     */
    public void buildAllComponents(Long chessId, MoveParamVO param, 
                                 PositionComponent positionComponent,
                                 MovementComponent movementComponent,
                                 CombatComponent combatComponent,
                                 StatusComponent statusComponent) {
        // 更新位置组件
        PositionComponent posComp = buildPositionComponent(chessId);
        positionComponent.setHexId(posComp.getHexId());
        positionComponent.setMapId(posComp.getMapId());
        
        // 更新移动组件
        MovementComponent movComp = buildMovementComponent(param);
        movementComponent.setPath(movComp.getPath());
        movementComponent.setEndHexagonList(movComp.getEndHexagonList());
        movementComponent.setDieFlag(movComp.getDieFlag());
        
        // 更新战斗组件
        CombatComponent comComp = buildCombatComponent(param);
        combatComponent.setMoveWeaponDTOList(comComp.getMoveWeaponDTOList());
        combatComponent.setDead(comComp.isDead());
        
        // 更新状态组件
        StatusComponent staComp = buildStatusComponent(chessId);
        // 状态组件的更新逻辑
    }
    
    /**
     * 为指定棋子构建所有相关组件 (突击命令)
     */
    public void buildAllComponents(Long chessId, AssaultParamVO param,
                                 PositionComponent positionComponent,
                                 AssaultComponent assaultComponent) {
        // 更新位置组件
        PositionComponent posComp = buildPositionComponent(chessId);
        positionComponent.setHexId(posComp.getHexId());
        positionComponent.setMapId(posComp.getMapId());
        
        // 更新突击组件
        AssaultComponent assComp = buildAssaultComponent(param);
        assaultComponent.setChessIdList(assComp.getChessIdList());
        assaultComponent.setTargetHexId(assComp.getTargetHexId());
        assaultComponent.setUuid(assComp.getUuid());
        assaultComponent.setDeathChessIdList(assComp.getDeathChessIdList());
        assaultComponent.setAttackChessNames(assComp.getAttackChessNames());
        assaultComponent.setDefenseChessNames(assComp.getDefenseChessNames());
        assaultComponent.setResult(assComp.getResult());
        assaultComponent.setHandled(assComp.isHandled());
        assaultComponent.setFacilityDamage(assComp.getFacilityDamage());
        assaultComponent.setAttackType(assComp.getAttackType());
        assaultComponent.setRetreatChess(assComp.getRetreatChess());
    }
}