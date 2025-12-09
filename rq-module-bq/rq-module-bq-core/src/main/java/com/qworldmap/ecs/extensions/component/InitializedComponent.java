package com.qworldmap.ecs.extensions.component;

import com.qworldmap.ecs.EcsComponent;

public class InitializedComponent implements EcsComponent {
    private InitializedComponent(){}
    private static final InitializedComponent INSTANCE = new InitializedComponent();
    public static InitializedComponent generate() {
        return INSTANCE;
    }
}