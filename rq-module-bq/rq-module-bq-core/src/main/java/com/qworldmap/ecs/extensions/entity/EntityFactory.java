package com.qworldmap.ecs.extensions.entity;

import com.qworldmap.ecs.core.EcsEntityManager;
import com.qworldmap.ecs.Entity;

public interface EntityFactory {
    Entity create(EcsEntityManager ecsEntityManager);
    int typeId();
}
