package com.example.mob_kv.game

import androidx.compose.ui.geometry.Offset

// Dimensions
const val SPACESHIP_SIZE = 56f
const val ALIEN_SIZE = 60f
const val LASER_WIDTH = 4f
const val LASER_HEIGHT = 22f

// Speeds (pixels per frame)
const val ALIEN_SPEED = 5f
const val LASER_SPEED = 19f
const val SPACESHIP_TILT_MULT = 5f // scales tilt → target velocity

const val SHIP_ACCEL = 0.15f // how quickly velocity goes UP (0=never, 1=instant)
const val SHIP_FRICTION = 0.80f // how quickly velocity goes DOWN
const val SHIP_MAX_SPEED = 18f

//  Spawn / timing
/** 1000ms divided by 16 = about 60 ticks per second (more would cause lag)
* tick -> a moment in which the game is updated */
const val REFRESH_RATE_INTERVAL_MS = 16L
const val ALIEN_SPAWN_INTERVAL_MS = 100L
const val LASER_BURST_INTERVAL_MS = 300L
const val TARGET_UPDATE_INTERVAL_MS = 1_000L // how often aliens re-aim at the ship
const val BURST_SPREAD_PX = 14f // how spaced out the lasers are horizontally

/** Position is the TOP-LEFT corner of each entity's bounding box. */
data class Spaceship(
    val position: Offset
)

data class Alien(
    val id : Int,
    // Offset is an object that can be used for both position and movement
    val position : Offset,
    val direction : Offset = Offset(0f, 1f)  // default: straight down until first update
)

data class Laser(
    val id : Int,
    val position : Offset
)

// starting game values that change as the game progresses and need to be remembered
data class GameState(
    val spaceship : Spaceship = Spaceship(Offset(0f, 0f)),
    val aliens : List<Alien> = emptyList(),
    val lasers : List<Laser> = emptyList(),
    val score : Int = 0,
    val phase : GamePhase = GamePhase.IDLE
)

sealed interface GamePhase {
    data object IDLE : GamePhase
    data object RUNNING : GamePhase
    data object PAUSED : GamePhase
    // carries the final score so it can be displayed
    data class  DEAD(val finalScore: Int) : GamePhase
}
