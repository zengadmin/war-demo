package com.rq.satellite.module.bq.service.deduce.ecs.handler;

import com.rq.satellite.framework.common.pojo.CommonResult;
import com.rq.satellite.module.bq.controller.admin.command.vo.AssaultParamVO;
import com.rq.satellite.module.bq.engine.annotation.CmdHandlerType;
import com.rq.satellite.module.bq.enums.CmdCodeEnums;
import com.rq.satellite.module.bq.service.deduce.ecs.ECSManager;
import com.rq.satellite.module.bq.service.deduce.ecs.component.*;
import com.rq.satellite.module.bq.service.deduce.ecs.system.AssaultSystem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * ECS-based implementation of the assault command handler
 * Uses Entity-Component-System architecture instead of traditional OOP inheritance
 */
@Slf4j
@Service
@CmdHandlerType(CmdCodeEnums.ZS_CMD_ASSAULT)
public class ECSAssaultCommandHandler extends AbstractECSCommandHandler<AssaultParamVO> {

    @Autowired
    private AssaultSystem assaultSystem;

    @Resource
    private ECSManager ecsManager;

    @Autowired
    private ComponentBuilder componentBuilder;

    @Override
    protected CommonResult<?> executeCommandECS(AssaultParamVO param) {
        try {
            log.debug("开始执行突击命令ECS处理，棋子ID: {}", param.getChessId());

            // 获取或创建实体
            long entityId = getOrCreateEntity(param);

            // 获取或创建组件
            PositionComponent positionComponent = getOrCreateComponent(entityId, PositionComponent.class, param);
            AssaultComponent assaultComponent = getOrCreateComponent(entityId, AssaultComponent.class, param);

            // 使用ComponentBuilder更新组件数据
            componentBuilder.buildAllComponents(param.getChessId(), param, positionComponent, assaultComponent);

            // 执行突击逻辑
            assaultSystem.executeAssault(param, positionComponent, assaultComponent);

            // 更新组件到ECSManager
            updateComponents(entityId, positionComponent, assaultComponent);

            log.debug("突击命令ECS处理完成，棋子ID: {}", param.getChessId());
            return CommonResult.success();
        } catch (Exception e) {
            log.error("执行突击命令时出错: ", e);
            return CommonResult.error(500, "执行突击命令时出错: " + e.getMessage());
        }
    }

    @Override
    protected void handleCommandResultECS(AssaultParamVO param) {
        try {
            log.debug("开始处理突击命令结果，棋子ID: {}", param.getChessId());

            // 获取实体ID
            long entityId = getOrCreateEntity(param);

            // 从ECSManager获取组件
            PositionComponent positionComponent = ecsManager.getComponent(entityId, PositionComponent.class);
            AssaultComponent assaultComponent = ecsManager.getComponent(entityId, AssaultComponent.class);

            // 如果任何组件为空，创建默认组件
            if (positionComponent == null) positionComponent = new PositionComponent();
            if (assaultComponent == null) assaultComponent = new AssaultComponent();

            // 处理突击结果
            assaultSystem.handleAssaultResult(param, positionComponent, assaultComponent);

            // 更新组件
            updateComponents(entityId, positionComponent, assaultComponent);

            log.debug("突击命令结果处理完成，棋子ID: {}", param.getChessId());
        } catch (Exception e) {
            log.error("处理突击命令结果时出错: ", e);
        }
    }

    @Override
    protected CommonResult<?> validateCommand(AssaultParamVO param) {
        try {
            log.debug("开始验证突击命令，棋子ID: {}", param.getChessId());

            long entityId = getOrCreateEntity(param);
            AssaultComponent assaultComponent = getOrCreateComponent(entityId, AssaultComponent.class, param);

            boolean isValid = assaultSystem.validateAssault(param, assaultComponent);

            if (!isValid) {
                log.warn("突击验证失败，棋子ID: {}", param.getChessId());
                return CommonResult.error(400, "突击验证失败");
            }

            log.debug("突击命令验证通过，棋子ID: {}", param.getChessId());
            return CommonResult.success();
        } catch (Exception e) {
            log.error("验证突击命令时出错: ", e);
            return CommonResult.error(500, "验证突击命令时出错: " + e.getMessage());
        }
    }

    @Override
    protected CommonResult sendCmd(AssaultParamVO param) {
        log.debug("发送突击命令到缓存，棋子ID: {}", param.getChessId());
        // 添加命令到缓存
        super.addCommand(param);
        return CommonResult.success();
    }

    @Override
    protected CommonResult cmdValidate(AssaultParamVO param) {
        log.debug("验证突击命令参数，棋子ID: {}", param.getChessId());
        // 删除现有命令
        super.deleteCommand(param);
        return CommonResult.success();
    }

    /**
     * 获取或创建实体
     */
    private long getOrCreateEntity(AssaultParamVO param) {
        // 使用棋子ID作为实体ID，确保唯一性
        long entityId = param.getChessId();
        if (!ecsManager.hasEntity(entityId)) {
            ecsManager.createEntity(entityId);
            log.debug("为棋子创建新实体，棋子ID: {}", entityId);
        }
        return entityId;
    }

    /**
     * 获取或创建组件
     */
    private <T> T getOrCreateComponent(long entityId, Class<T> componentClass, AssaultParamVO param) {
        T component = ecsManager.getComponent(entityId, componentClass);
        if (component == null) {
            component = createComponent(componentClass, param);
            ecsManager.addComponent(entityId, component);
            log.debug("为实体创建新组件，实体ID: {}, 组件类型: {}", entityId, componentClass.getSimpleName());
        }
        return component;
    }

    /**
     * 创建组件
     */
    @SuppressWarnings("unchecked")
    private <T> T createComponent(Class<T> componentClass, AssaultParamVO param) {
        if (PositionComponent.class.isAssignableFrom(componentClass)) {
            return (T) componentBuilder.buildPositionComponent(param.getChessId());
        } else if (AssaultComponent.class.isAssignableFrom(componentClass)) {
            return (T) componentBuilder.buildAssaultComponent(param);
        }
        log.warn("创建未知类型的组件: {}", componentClass.getName());
        throw new IllegalArgumentException("不支持的组件类型: " + componentClass.getName());
    }

    /**
     * 更新组件到ECSManager
     */
    private void updateComponents(long entityId, Object... components) {
        for (Object component : components) {
            if (component != null) {
                ecsManager.addComponent(entityId, component);
            }
        }
    }
}