package com.rq.satellite.module.bq.service.deduce.ecs.system;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 管理所有ECS系统
 * 负责系统注册、初始化和协调
 */
@Slf4j
@Component
public class SystemManager {
    
    private final List<Object> systems = new ArrayList<>();
    private final ConcurrentMap<Class<?>, Object> systemMap = new ConcurrentHashMap<>();
    
    /**
     * 注册系统
     * @param system 要注册的系统
     */
    public void registerSystem(Object system) {
        if (system != null) {
            systems.add(system);
            systemMap.put(system.getClass(), system);
            log.debug("注册系统: {}", system.getClass().getSimpleName());
        }
    }
    
    /**
     * 根据类型获取系统
     * @param systemType 系统类型
     * @return 系统实例，如果未找到则返回null
     */
    @SuppressWarnings("unchecked")
    public <T> T getSystem(Class<T> systemType) {
        T system = (T) systemMap.get(systemType);
        if (system == null) {
            log.debug("未找到系统: {}", systemType.getSimpleName());
        }
        return system;
    }
    
    /**
     * 检查是否存在指定类型的系统
     * @param systemType 系统类型
     * @return 如果存在返回true，否则返回false
     */
    public boolean hasSystem(Class<?> systemType) {
        return systemMap.containsKey(systemType);
    }
    
    /**
     * 初始化所有已注册的系统
     */
    public void initializeSystems() {
        log.info("开始初始化所有系统，系统数量: {}", systems.size());
        
        for (Object system : systems) {
            try {
                if (system instanceof Initializable) {
                    ((Initializable) system).initialize();
                    log.debug("初始化系统: {}", system.getClass().getSimpleName());
                }
            } catch (Exception e) {
                log.error("初始化系统时出错: {}", system.getClass().getSimpleName(), e);
            }
        }
        
        log.info("所有系统初始化完成");
    }
    
    /**
     * 更新所有已注册的系统
     */
    public void updateSystems() {
        for (Object system : systems) {
            try {
                if (system instanceof Updatable) {
                    ((Updatable) system).update();
                }
            } catch (Exception e) {
                log.error("更新系统时出错: {}", system.getClass().getSimpleName(), e);
            }
        }
    }
    
    /**
     * 获取系统数量
     * @return 系统数量
     */
    public int getSystemCount() {
        return systems.size();
    }
    
    /**
     * 获取所有系统类型
     * @return 系统类型列表
     */
    public List<Class<?>> getSystemTypes() {
        List<Class<?>> systemTypes = new ArrayList<>();
        for (Object system : systems) {
            systemTypes.add(system.getClass());
        }
        return systemTypes;
    }
    
    /**
     * 清空所有系统
     */
    public void clear() {
        systems.clear();
        systemMap.clear();
        log.info("清空所有系统");
    }
    
    /**
     * 可初始化系统的接口
     */
    public interface Initializable {
        void initialize();
    }
    
    /**
     * 可更新系统的接口
     */
    public interface Updatable {
        void update();
    }
}