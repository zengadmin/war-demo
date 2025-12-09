package com.qworldmap.ecs.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.qworldmap.ecs.EcsCleanable;
import com.qworldmap.ecs.EcsSystem;
import com.qworldmap.ecs.EcsSystemGroup;
import com.qworldmap.ecs.EcsWorld;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Set;

public class EcsSystemManager implements EcsCleanable {
    private static final Logger logger = LogManager.getLogger(EcsSystemManager.class);

    private final EcsWorld world;
    private final SortableSystemList topLevelSystems = new SortableSystemList();
    private EcsSystem currentTopSystem;
    private EcsClassScanner ecsClassScanner;

    public EcsSystemManager(final EcsWorld world) {
        this.world = world;
    }

    public void init(EcsClassScanner ecsClassScanner) {
        this.ecsClassScanner = ecsClassScanner;
        for (Class<? extends EcsSystem> systemClz : ecsClassScanner.getTopSystemClasses()) {
            EcsSystem system = createSystem(systemClz);
            topLevelSystems.addSystem(system);
        }
        topLevelSystems.tryReorderSystem();
        logger.info("{} order: {}", this.getClass().getSimpleName(), topLevelSystems);
    }

    public <T extends EcsSystem> T createSystem(Class<T> systemClass) {
        T system;
        try {
            // 首先尝试无参构造函数
            try {
                system = systemClass.getConstructor().newInstance();
            } catch (NoSuchMethodException e) {
                // 如果没有无参构造函数，则使用第一个可用的构造函数
                Constructor<T> constructor = (Constructor<T>) systemClass.getDeclaredConstructors()[0];
                constructor.setAccessible(true);

                // 为构造函数创建默认参数
                Class<?>[] paramTypes = constructor.getParameterTypes();
                Object[] args = new Object[paramTypes.length];
                for (int i = 0; i < paramTypes.length; i++) {
                    args[i] = getDefaultValue(paramTypes[i]);
                }

                system = constructor.newInstance(args);
            }
            system.init(this);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
        return system;
    }
// ... existing code ...

    // 在createSystem方法后添加这个辅助方法
    private Object getDefaultValue(Class<?> type) {
        if (type.isPrimitive()) {
            if (type == boolean.class) {
                return false;
            }
            if (type == char.class) {
                return '\0';
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            if (type == float.class) {
                return 0.0f;
            }
            if (type == double.class) {
                return 0.0d;
            }
        }
        return null;
    }

    public EcsWorld getWorld() {
        return world;
    }

    @Override
    public void clean() {
        topLevelSystems.clean();
        this.currentTopSystem = null;
    }

    public void update() {
        for (EcsSystem systemGroup : topLevelSystems.getSortedSystem()) {
            this.currentTopSystem = systemGroup;
            systemGroup.tryUpdate();
        }
    }

    public EcsSystem getCurrentSystemGroup() {
        return currentTopSystem;
    }

    public Set<Class<? extends EcsSystem>> getSystemInGroup(EcsSystemGroup ecsSystemGroup) {
        return ecsClassScanner.getChildSystem(ecsSystemGroup.getClass());
    }
}
