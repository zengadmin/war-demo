package com.qworldmap.ecs.command;

import com.qworldmap.ecs.EcsComponent;
import com.qworldmap.ecs.Entity;

public class SystemCommandRemoveComponent implements EcsCommand {
    private final Entity entity;
    private final Class<? extends EcsComponent> componentCls;

    public SystemCommandRemoveComponent(Entity entity, Class<? extends EcsComponent> componentCls) {
        this.entity = entity;
        this.componentCls = componentCls;
    }

    @Override
    public void execute() {
        entity.removeComponent(componentCls);
    }
}
