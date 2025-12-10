package com.rq.satellite.module.bq.service.deduce.ecs.system;

import cn.hutool.core.util.ObjectUtil;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.module.bq.controller.admin.command.vo.LightWeaponParamVO;
import com.rq.satellite.module.bq.controller.admin.command.vo.MoveParamVO;
import com.rq.satellite.module.bq.dal.dataobject.process.ProcessChessDO;
import com.rq.satellite.module.bq.enums.ChessStatusEnums;
import com.rq.satellite.module.bq.enums.DeathStatusEnum;
import com.rq.satellite.module.bq.service.deduce.dto.PushDTO;
import com.rq.satellite.module.bq.service.deduce.ecs.ECSManager;
import com.rq.satellite.module.bq.service.deduce.ecs.component.*;
import com.rq.satellite.module.bq.service.deduce.effect.MoveEffectDTO;
import com.rq.satellite.module.bq.service.deduce.effect.MoveWeaponDTO;
import com.rq.satellite.module.bq.service.deduce.handler.zs.attack.LightWeaponCmdHandler;
import com.rq.satellite.module.bq.service.deduce.hexagon.Hexagon;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.bq.service.deduce.service.FirePowerService;
import com.rq.satellite.module.bq.service.deduce.service.WeaponService;
import com.rq.satellite.module.bq.service.process.ProcessChessService;
import com.rq.satellite.module.bq.service.deduce.service.PushService;
import com.rq.satellite.module.bq.enums.WebsocketCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MovementSystem implements SystemManager.Initializable {
    
    @Resource
    private ProcessChessService processChessService;
    
    @Resource
    private WeaponService weaponService;
    
    @Resource
    private FirePowerService firePowerService;
    
    @Resource
    private LightWeaponCmdHandler lightWeaponCmdHandler;
    
    @Resource
    private PushService pushService;
    
    @Resource
    private SystemManager systemManager;
    
    @Resource
    private ECSManager ecsManager;
    
    @PostConstruct
    public void registerSelf() {
        systemManager.registerSystem(this);
    }
    
    @Override
    public void initialize() {
        log.info("MovementSystem initialized");
    }
    
    /**
     * Execute movement command using ECS approach
     */
    public void executeMovement(MoveParamVO param, 
                              PositionComponent positionComponent,
                              MovementComponent movementComponent,
                              CombatComponent combatComponent,
                              StatusComponent statusComponent) {
        
        log.debug("执行移动命令，棋子ID: {}", param.getChessId());
        
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        if (processChess == null) {
            log.warn("未找到棋子，棋子ID: {}", param.getChessId());
            return;
        }
        
        List<ProcessChessDO> enemyChess = getEnemyChess(param, processChess, null);
        
        // 获取地敌方的埋伏单位棋子
        enemyChess = enemyChess.stream()
                .filter(processChessDO -> processChessDO.getStatus().equals(ChessStatusEnums.AMBUSH.getCode()))
                .collect(Collectors.toList());
                
        LinkedList<String> movePath = new LinkedList<>();
        LinkedList<String> path = movementComponent.getPath();
        List<MoveWeaponDTO> moveWeaponDTOList = new ArrayList<>();
        
        for (int i = 0; i < path.size(); i++) {
            String currentHexagon = path.get(i);
            //同格敌方棋子检查
            List<ProcessChessDO> enemySameHexChess = getEnemyChess(param, processChess, currentHexagon);
            if (ObjectUtil.isNotEmpty(enemySameHexChess)) {
                log.debug("发现同格敌方棋子，停止移动，位置: {}", currentHexagon);
                break;
            }
            
            if (ObjectUtil.isNotEmpty(enemyChess)) {
                ProcessChessDO buriedChess = getBuriedChess(param, enemyChess, currentHexagon);
                if (ObjectUtil.isNotEmpty(buriedChess)) {
                    log.debug("发现埋伏棋子，执行轻武器攻击，位置: {}", currentHexagon);
                    // 删除埋伏棋子
                    Iterator<ProcessChessDO> iterator = enemyChess.iterator();
                    while (iterator.hasNext()) {
                        if (iterator.next() == buriedChess) {
                            iterator.remove();
                            break;
                        }
                    }
                    
                    // 执行轻武器攻击
                    executeLightWeaponFire(param, processChess, buriedChess);
                    MoveWeaponDTO moveWeaponDTO = new MoveWeaponDTO();
                    moveWeaponDTO.setTargetChessId(buriedChess.getId());
                    moveWeaponDTO.setTargetHexagon(buriedChess.getHexId());
                    moveWeaponDTO.setCurrentHexagon(currentHexagon);
                    moveWeaponDTOList.add(moveWeaponDTO);
                    processChess = processChessService.getProcessChess(param.getChessId());
                    movePath.add(currentHexagon);
                    
                    // 更新埋伏的棋子状态为未行动
                    processChessService.updateChessStatus(buriedChess.getProcessId(), buriedChess.getId(), ChessStatusEnums.NO_ACTION.getCode());
                    
                    if (processChess != null && DeathStatusEnum.DEATH.getCode().equals(processChess.getDeathStatus())) {
                        movementComponent.setDieFlag(Boolean.TRUE);
                        log.debug("棋子被消灭，设置死亡标志");
                        break;
                    }
                }
            }
            
            // 相邻检查
            List<Hexagon> neighborsHexagonNum = HexagonUtil.getNeighborsHexagonNum(currentHexagon, param.getMapId());
            boolean hasEnemy = false;
            for (Hexagon neighborHexagonNum : neighborsHexagonNum) {
                List<ProcessChessDO> enemyProcessChessDOSList = getEnemyChess(param, processChess, neighborHexagonNum.getId());
                if (ObjectUtil.isNotEmpty(enemyProcessChessDOSList)) {
                    hasEnemy = true;
                    log.debug("发现相邻敌方棋子，位置: {}", neighborHexagonNum.getId());
                    break; // 发现敌方棋子即停止
                }
            }
            
            movePath.add(currentHexagon);
            if (hasEnemy) {
                log.debug("因发现敌方棋子而停止移动");
                break;
            }
        }
        
        // Update components
        movementComponent.setMovePath(movePath);
        movementComponent.setMoveWeaponDTOList(moveWeaponDTOList);
        
        log.debug("移动命令执行完成，最终路径长度: {}", movePath.size());
    }

    /**
     * Handle movement results using ECS approach
     */
    public void handleMovementResult(MoveParamVO param,
                                   PositionComponent positionComponent,
                                   MovementComponent movementComponent,
                                   CombatComponent combatComponent,
                                   StatusComponent statusComponent) {
        
        log.debug("处理移动结果，棋子ID: {}", param.getChessId());
        
        ProcessChessDO processChess = processChessService.getProcessChess(param.getChessId());
        if (processChess == null) {
            log.warn("未找到棋子，无法处理移动结果，棋子ID: {}", param.getChessId());
            return;
        }
        
        if (ObjectUtil.isNotEmpty(movementComponent.getMovePath())) {
            // 机动过程种遇到埋伏棋子执行的轻武器射击效果处理
            List<MoveWeaponDTO> moveWeaponDTOList = movementComponent.getMoveWeaponDTOList();
            pushMoveEffect(param, moveWeaponDTOList);
            
            String beforeHexId = positionComponent.getHexId();
            positionComponent.setHexId(movementComponent.getMovePath().getLast());
            
            // 设置为机动状态
            statusComponent.setStatus(ChessStatusEnums.MOVE);
            
            String report = String.format("棋子%s从%s机动到%s", processChess.getChessName(), beforeHexId, movementComponent.getMovePath().getLast());
            log.info("移动报告: {}", report);
            // Note: Report handling would need to be moved to another system
        }
        
        // param.getDieFlag()可能为null
        if (Boolean.TRUE.equals(movementComponent.getDieFlag())) {
            statusComponent.setDeathStatus(DeathStatusEnum.DEATH);
            log.info("棋子死亡，棋子ID: {}", param.getChessId());
            // Death handling would need to be moved to another system
        }
        
        // Update the chess data in the database
        processChessService.updateProcessChessData(processChess);
        log.debug("棋子数据更新完成，棋子ID: {}", param.getChessId());
    }

    /**
     * Validate movement command using ECS approach
     */
    public boolean validateMovement(MoveParamVO param, MovementComponent movementComponent) {
        log.debug("验证移动命令，棋子ID: {}", param.getChessId());
        
        try {
            // 获取棋子机动力
            ProcessChessDO chessProps = processChessService.getChessProps(param.getProcessId(), param.getChessId());
            if (chessProps == null) {
                log.warn("未找到棋子属性，棋子ID: {}", param.getChessId());
                return false;
            }
            
            int movePower = chessProps.getMotionForce();
            movementComponent.setMovePower(movePower);
            
            if (movePower < 0) {
                log.warn("棋子机动力不足，棋子ID: {}, 机动力: {}", param.getChessId(), movePower);
                return false;
            }
            
            log.debug("移动命令验证通过，棋子ID: {}, 机动力: {}", param.getChessId(), movePower);
            return true;
        } catch (Exception e) {
            log.error("验证移动命令时出错，棋子ID: {}", param.getChessId(), e);
            return false;
        }
    }

    /**
     * Process all entities with movement components
     */
    public void processAllMovements() {
        log.debug("处理所有移动实体");
        
        // 获取所有具有MovementComponent的实体
        Iterable<Long> entities = ecsManager.getEntitiesWithComponents(MovementComponent.class);
        for (Long entityId : entities) {
            // 获取相关组件
            PositionComponent positionComponent = ecsManager.getComponent(entityId, PositionComponent.class);
            MovementComponent movementComponent = ecsManager.getComponent(entityId, MovementComponent.class);
            CombatComponent combatComponent = ecsManager.getComponent(entityId, CombatComponent.class);
            StatusComponent statusComponent = ecsManager.getComponent(entityId, StatusComponent.class);
            
            // 如果有需要处理的移动，则执行处理逻辑
            // 这里可以根据具体业务需求来实现
        }
        
        log.debug("所有移动实体处理完成");
    }

    private List<ProcessChessDO> getEnemyChess(MoveParamVO param, ProcessChessDO processChess, String hexagonNum) {
        try {
            com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO processChessSaveReqVO = 
                new com.rq.satellite.module.bq.controller.admin.process.vo.chess.ProcessChessSaveReqVO();
            processChessSaveReqVO.setProcessId(param.getProcessId());
            //敌方阵营code
            processChessSaveReqVO.setCampCode(
                com.rq.satellite.module.bq.enums.CampEnum.BLUE.getCode().equals(processChess.getCampCode()) ? 
                com.rq.satellite.module.bq.enums.CampEnum.RED.getCode() : 
                com.rq.satellite.module.bq.enums.CampEnum.BLUE.getCode()
            );
            processChessSaveReqVO.setHexId(hexagonNum);
            processChessSaveReqVO.setMapType(param.getDeductionType());
            processChessSaveReqVO.setDeathStatus(com.rq.satellite.module.bq.enums.DeathStatusEnum.ALIVE.getCode());
            return processChessService.getProcessChessList(processChessSaveReqVO);
        } catch (Exception e) {
            log.error("获取敌方棋子时出错", e);
            return Collections.emptyList();
        }
    }

    private ProcessChessDO getBuriedChess(MoveParamVO moveParamVO, List<ProcessChessDO> enemyProcessChessDOSList, String hexagonNum) {
        // 取出一个符合埋伏的单位棋子 是否满足轻武器射击条件  通视和射程判断
        for (ProcessChessDO enemyProcessChessDO : enemyProcessChessDOSList) {
            // 同视判断
            Boolean linedOfSight = lineOfSight(enemyProcessChessDO.getHexId(), hexagonNum, moveParamVO);
            if (linedOfSight) {
                ProcessChessDO attackerProps = processChessService.getChessProps(moveParamVO.getProcessId(), enemyProcessChessDO.getId());
                if (attackerProps != null) {
                    Integer lightWeaponShootRange = attackerProps.getLightWeaponShootRange();
                    // 获取射距
                    int distance = HexagonUtil.distanceBetweenHexNums(enemyProcessChessDO.getHexId(), hexagonNum);
                    if (lightWeaponShootRange != null && lightWeaponShootRange > distance) {
                        return enemyProcessChessDO;
                    }
                }
            }
        }
        return null;
    }

    private Boolean lineOfSight(String hexNumA, String hexNumB, MoveParamVO param) {
        try {
            List<Hexagon> hexagons = HexagonUtil.hexagonBetweenHexNums(hexNumA, hexNumB);
            for (Hexagon hexagon : hexagons) {
                Hexagon hexagonByMap = HexagonUtil.getHexagonByMap(hexagon.getId(), param.getMapId());
                // 如果地图中找不到该六边形，默认视为可通行（或根据业务决定）
                if (hexagonByMap == null) {
                    continue; // 或者 return false; 视需求而定
                }
                String terrainCode = hexagonByMap.getTerrainCode();
                // 检查是否为阻挡视线的地形
                if (param.getDeductionType().equals(com.rq.satellite.module.bq.enums.DeductionTypeEnum.ZS.getCode())) {
                    if (com.rq.satellite.module.bq.enums.TerrainEnum.ZS_JZBY.getCode().equals(terrainCode)
                            || com.rq.satellite.module.bq.enums.TerrainEnum.ZS_PTSN.getCode().equals(terrainCode)
                            || com.rq.satellite.module.bq.enums.TerrainEnum.ZS_JGSN.getCode().equals(terrainCode)
                            || com.rq.satellite.module.bq.enums.TerrainEnum.ZS_FWRK.getCode().equals(terrainCode)
                            || com.rq.satellite.module.bq.enums.TerrainEnum.ZS_PTSN_SCSS.getCode().equals(terrainCode)
                            || com.rq.satellite.module.bq.enums.TerrainEnum.ZS_PTSN_CCSS.getCode().equals(terrainCode)
                            || com.rq.satellite.module.bq.enums.TerrainEnum.ZS_JZBY_SCSS.getCode().equals(terrainCode)
                            || com.rq.satellite.module.bq.enums.TerrainEnum.ZS_JZBY_CCSS.getCode().equals(terrainCode)
                    ) {
                        return false; // 视线被阻挡
                    }
                }
            }
            return true; // 无障碍，视线通畅
        } catch (Exception e) {
            log.error("计算视线时出错，从{}到{}", hexNumA, hexNumB, e);
            return true; // 出错时默认视线通畅
        }
    }

    /**
     * 轻武器射击
     *
     * @param moveParamVO
     * @param processChess
     * @param buriedEnemyChess
     * @return processChess是否被消灭
     */
    public void executeLightWeaponFire(MoveParamVO moveParamVO, ProcessChessDO processChess, ProcessChessDO buriedEnemyChess) {
        try {
            LightWeaponParamVO param = BeanUtils.toBean(moveParamVO, LightWeaponParamVO.class);
            param.setTargetChessId(processChess.getId());
            param.setChessId(buriedEnemyChess.getId());
            lightWeaponCmdHandler.executeCommand(param);
            lightWeaponCmdHandler.commandResult(param);
            log.debug("轻武器射击执行完成，攻击者: {}, 被攻击者: {}", buriedEnemyChess.getId(), processChess.getId());
        } catch (Exception e) {
            log.error("执行轻武器射击时出错，攻击者: {}, 被攻击者: {}", buriedEnemyChess.getId(), processChess.getId(), e);
        }
    }

    private void pushMoveEffect(MoveParamVO param, List<MoveWeaponDTO> moveWeaponDTOList) {
        try {
            PushDTO pushDTO = new PushDTO();
            pushDTO.setProcessId(param.getProcessId());
            pushDTO.setMapType(param.getDeductionType());
            List<String> campCodeList = new ArrayList<>();
            campCodeList.add(param.getCampCode());
            campCodeList.add(com.rq.satellite.module.bq.enums.CampEnum.ADMIN.getCode());
            pushDTO.setCampCodeList(campCodeList);
            MoveEffectDTO moveEffectDTO = new MoveEffectDTO();
            moveEffectDTO.setMovePath(param.getMovePath());
            moveEffectDTO.setMoveWeaponDTOList(moveWeaponDTOList);
            moveEffectDTO.setChessId(param.getChessId());
            moveEffectDTO.setEndHexagonList(param.getEndHexagonList());
            pushDTO.setPushData(moveEffectDTO);
            pushDTO.setPushCode(WebsocketCodeEnum.MOVE_EFFECT.getCode());
            pushService.pushData(pushDTO);
            log.debug("推送移动效果完成，棋子ID: {}", param.getChessId());
        } catch (Exception e) {
            log.error("推送移动效果时出错，棋子ID: {}", param.getChessId(), e);
        }
    }
}