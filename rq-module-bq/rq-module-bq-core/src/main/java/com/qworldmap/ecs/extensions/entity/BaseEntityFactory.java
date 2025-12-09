package com.qworldmap.ecs.extensions.entity;

import com.qworldmap.ecs.EcsComponent;
import com.qworldmap.ecs.core.EcsEntityManager;
import com.qworldmap.ecs.Entity;

import java.util.Collection;

public abstract class BaseEntityFactory implements EntityFactory {
    @Override
    public Entity create(EcsEntityManager ecsEntityManager) {
        return ecsEntityManager.createEntityInstance(typeId(), generateComponent());
    }

    protected abstract Collection<EcsComponent> generateComponent();
}