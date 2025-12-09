package com.qworldmap.ecs.extensions.component;

import com.qworldmap.ecs.EcsComponent;

public class DestroyingComponent implements EcsComponent {
    private DestroyingComponent(){}

    private static final DestroyingComponent INSTANCE = new DestroyingComponent();
    public static EcsComponent generate() {
        return INSTANCE;
    }
}
