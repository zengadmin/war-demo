package com.rq.satellite.module.bq.service.deduce.ecs.component;

import lombok.Data;

import java.util.LinkedList;
import java.util.List;

@Data
public class MovementComponent {
    private LinkedList<String> path;
    private LinkedList<String> movePath;
    private List<String> endHexagonList;
    private Boolean dieFlag;
    private int movePower;
}