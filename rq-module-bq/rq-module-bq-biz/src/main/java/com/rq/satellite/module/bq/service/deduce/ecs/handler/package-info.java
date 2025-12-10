/**
 * ECS-based command handlers for the wargame deduction engine.
 * 
 * These handlers implement the Entity-Component-System architecture pattern,
 * replacing the traditional OOP inheritance hierarchy with a more flexible
 * composition-based approach.
 * 
 * Handlers coordinate with ECS systems to process game commands:
 * - AbstractECSCommandHandler: Base class for all ECS command handlers
 * - ECSMoveCommandHandler: Movement command implementation using ECS
 * 
 * 基于ECS的命令处理器用于战棋推演引擎。
 * 
 * 这些处理器实现了Entity-Component-System架构模式，
 * 用更灵活的组合方式替代了传统的面向对象编程继承层次结构。
 * 
 * 处理器与ECS系统协调处理游戏命令：
 * - AbstractECSCommandHandler：所有ECS命令处理器的基类
 * - ECSMoveCommandHandler：使用ECS的移动命令实现
 */
package com.rq.satellite.module.bq.service.deduce.ecs.handler;