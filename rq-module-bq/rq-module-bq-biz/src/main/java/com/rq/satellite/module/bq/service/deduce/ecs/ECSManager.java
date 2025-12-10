package com.rq.satellite.module.bq.service.deduce.ecs;

import com.rq.satellite.module.bq.service.deduce.ecs.component.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
public class ECSManager {
    
    // Entity storage: entityId -> componentType -> component
    private final Map<Long, Map<Class<?>, Object>> entities = new ConcurrentHashMap<>();
    
    // Component pools for efficient memory management
    private final Map<Class<?>, Map<Long, Object>> componentPools = new ConcurrentHashMap<>();
    
    /**
     * Create a new entity
     * @return entity ID
     */
    public long createEntity() {
        long entityId = System.nanoTime(); // Simple ID generation, in practice use a better approach
        entities.put(entityId, new HashMap<>());
        log.debug("创建新实体，ID: {}", entityId);
        return entityId;
    }
    
    /**
     * Create an entity with a specific ID
     * @param entityId the ID to use for the entity
     */
    public void createEntity(long entityId) {
        entities.put(entityId, new HashMap<>());
        log.debug("创建新实体，ID: {}", entityId);
    }
    
    /**
     * Check if an entity exists
     * @param entityId the entity ID to check
     * @return true if the entity exists, false otherwise
     */
    public boolean hasEntity(long entityId) {
        return entities.containsKey(entityId);
    }
    
    /**
     * Add a component to an entity
     */
    public <T> void addComponent(long entityId, T component) {
        if (!entities.containsKey(entityId)) {
            createEntity(entityId);
        }
        
        Class<?> componentType = component.getClass();
        entities.get(entityId).put(componentType, component);
        
        // Add to component pool for easy querying
        componentPools.computeIfAbsent(componentType, k -> new ConcurrentHashMap<>())
                     .put(entityId, component);
                     
        log.debug("为实体添加组件，实体ID: {}, 组件类型: {}", entityId, componentType.getSimpleName());
    }
    
    /**
     * Get a component from an entity
     */
    @SuppressWarnings("unchecked")
    public <T> T getComponent(long entityId, Class<T> componentType) {
        Map<Class<?>, Object> entityComponents = entities.get(entityId);
        if (entityComponents != null) {
            return (T) entityComponents.get(componentType);
        }
        log.debug("未找到实体的组件，实体ID: {}, 组件类型: {}", entityId, componentType.getSimpleName());
        return null;
    }
    
    /**
     * Get all components of a specific type from all entities
     */
    @SuppressWarnings("unchecked")
    public <T> Map<Long, T> getAllComponentsOfType(Class<T> componentType) {
        Map<Long, Object> components = componentPools.get(componentType);
        if (components != null) {
            return components.entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> (T) e.getValue()));
        }
        return new HashMap<>();
    }
    
    /**
     * Check if an entity has a specific component
     */
    public boolean hasComponent(long entityId, Class<?> componentType) {
        Map<Class<?>, Object> entityComponents = entities.get(entityId);
        boolean hasComponent = entityComponents != null && entityComponents.containsKey(componentType);
        log.debug("检查实体是否具有组件，实体ID: {}, 组件类型: {}, 结果: {}", entityId, componentType.getSimpleName(), hasComponent);
        return hasComponent;
    }
    
    /**
     * Get all entities with specific components
     */
    public Set<Long> getEntitiesWithComponents(Class<?>... componentTypes) {
        Set<Long> result = new HashSet<>();
        
        if (componentTypes.length > 0) {
            // Start with entities that have the first component type
            Map<Long, Object> firstComponentPool = componentPools.get(componentTypes[0]);
            if (firstComponentPool != null) {
                result.addAll(firstComponentPool.keySet());
            }
            
            // Filter by remaining component types
            for (int i = 1; i < componentTypes.length; i++) {
                Map<Long, Object> componentPool = componentPools.get(componentTypes[i]);
                if (componentPool == null) {
                    return new HashSet<>(); // Return empty set
                }
                
                result.retainAll(componentPool.keySet());
            }
        }
        
        log.debug("查询具有指定组件的实体，组件数量: {}, 结果数量: {}", componentTypes.length, result.size());
        return result;
    }
    
    /**
     * Get all component types for an entity
     */
    public Set<Class<?>> getComponentTypes(long entityId) {
        Map<Class<?>, Object> entityComponents = entities.get(entityId);
        if (entityComponents != null) {
            return entityComponents.keySet();
        }
        return new HashSet<>();
    }
    
    /**
     * Remove an entity and all its components
     */
    public void removeEntity(long entityId) {
        Map<Class<?>, Object> entityComponents = entities.remove(entityId);
        if (entityComponents != null) {
            // Remove from component pools
            for (Map.Entry<Class<?>, Object> entry : entityComponents.entrySet()) {
                Map<Long, Object> componentPool = componentPools.get(entry.getKey());
                if (componentPool != null) {
                    componentPool.remove(entityId);
                }
            }
            log.debug("移除实体及其所有组件，实体ID: {}", entityId);
        }
    }
    
    /**
     * Remove a component from an entity
     */
    public void removeComponent(long entityId, Class<?> componentType) {
        Map<Class<?>, Object> entityComponents = entities.get(entityId);
        if (entityComponents != null) {
            Object removedComponent = entityComponents.remove(componentType);
            if (removedComponent != null) {
                Map<Long, Object> componentPool = componentPools.get(componentType);
                if (componentPool != null) {
                    componentPool.remove(entityId);
                }
                log.debug("从实体移除组件，实体ID: {}, 组件类型: {}", entityId, componentType.getSimpleName());
            }
        }
    }
    
    /**
     * Get the total number of entities
     */
    public int getEntityCount() {
        return entities.size();
    }
    
    /**
     * Get the total number of components of a specific type
     */
    public int getComponentCount(Class<?> componentType) {
        Map<Long, Object> componentPool = componentPools.get(componentType);
        return componentPool != null ? componentPool.size() : 0;
    }
    
    /**
     * Clear all entities and components
     */
    public void clear() {
        entities.clear();
        componentPools.clear();
        log.info("清空所有实体和组件");
    }
}