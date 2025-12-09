package com.qworldmap.ecs.command;

import com.qworldmap.ecs.EcsComponent;
import com.qworldmap.ecs.Entity;

public class SystemCommandAddComponent implements EcsCommand {
    private final Entity entity;
    private final EcsComponent component;

    public SystemCommandAddComponent(Entity entity, EcsComponent component) {
        this.entity = entity;
        this.component = component;
    }

    @Override
    public void execute() {
        entity.addComponent(component);
    }
}
