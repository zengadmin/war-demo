/**
 * Entity-Component-System (ECS) implementation for the wargame deduction engine.
 * 
 * This package provides an alternative architecture to the traditional OOP approach,
 * organizing game logic around:
 * 
 * 1. Entities: Unique identifiers representing game objects (e.g., chess pieces)
 * 2. Components: Data containers that describe aspects of an entity
 * 3. Systems: Logic processors that operate on entities with specific components
 * 
 * Package structure:
 * - component: Data containers for entity attributes
 * - system: Logic processors that operate on components
 * - handler: Command handlers that use ECS architecture
 * - ECSManager: Central manager for entities and components
 */
package com.rq.satellite.module.bq.service.deduce.ecs;