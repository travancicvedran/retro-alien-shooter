package com.example.mob_kv.game

import androidx.compose.ui.geometry.Offset
import com.example.mob_kv.SoundManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class GameEngine(private val soundManager: SoundManager? = null) {

    // StateFlow allows UI to update on change and works with ViewModel and coroutines
    // Read and write
    private val _state = MutableStateFlow(GameState())
    // Read only
    val state: StateFlow<GameState> = _state

    private var nextAlienId = 0
    private var nextLaserId = 0

    // ? -> nullable type
    private var gameLoopJob : Job? = null
    private var alienSpawnJob : Job? = null
    private var laserFireJob : Job? = null
    private var targetUpdateJob : Job? = null

    private var screenWidth  = 0f
    private var screenHeight = 0f

    // Ship position
    private var shipX = 0f
    private var shipY = 0f

    // Ship velocity (pixels per tick)
    private var velX = 0f
    private var velY = 0f

    // Tilt input
    @Volatile private var tiltX = 0f
    @Volatile private var tiltY = 0f

    /** Baseline tilt captured at the start of the game
     * so the player's starting phone angle maps to zero movement */
    private var tiltBaseX = 0f
    private var tiltBaseY = 0f
    private var baselineCaptured = false

    // @Volatile -> do not cache value of these flags
    @Volatile private var pendingAlienSpawn = false
    @Volatile private var pendingFire = false
    @Volatile private var pendingAlienTargetUpdate = false


    fun setScreenSize(w: Float, h: Float) {
        screenWidth  = w
        screenHeight = h
        setShipSpawnPoint(w,h)
    }

    private fun setShipSpawnPoint(w: Float, h: Float) {
        if (_state.value.phase == GamePhase.IDLE) {
            shipX = w / 2f - SPACESHIP_SIZE  / 2f
            shipY = h * 0.85f
            _state.value = _state.value.copy(
                spaceship = Spaceship(Offset(shipX, shipY))
            )
        }
    }

    fun onTilt(x: Float, y: Float) {
        if (!baselineCaptured) {
            tiltBaseX = x
            tiltBaseY = y
            baselineCaptured = true
        }
        tiltX = x
        tiltY = y
    }

    fun start(scope: CoroutineScope) {
        baselineCaptured = false

        nextAlienId = 0
        nextLaserId = 0
        velX = 0f
        velY = 0f

        // clear pending flags from any previous run
        pendingAlienSpawn = false
        pendingFire = false
        pendingAlienTargetUpdate = false

        _state.value = GameState(
            spaceship = Spaceship(Offset(shipX, shipY)),
            aliens = emptyList(),
            lasers = emptyList(),
            score = 0,
            phase = GamePhase.RUNNING
        )
        launchLoops(scope)
    }

    fun pause() {
        if (_state.value.phase != GamePhase.RUNNING) return
        _state.value = _state.value.copy(phase = GamePhase.PAUSED)
        cancelLoops()
    }

    fun resume(scope: CoroutineScope) {
        if (_state.value.phase != GamePhase.PAUSED) return
        _state.value = _state.value.copy(phase = GamePhase.RUNNING)
        launchLoops(scope)
    }

    fun stop() {
        cancelLoops()
    }

    /** Only gameLoopJob writes to _state
     *  Other coroutines just control the flags that tick() reads
     *  This means there is no race condition */

    private fun launchLoops(scope: CoroutineScope) {
        gameLoopJob = scope.launch {
            while (isActive) { tick(); delay(REFRESH_RATE_INTERVAL_MS) }
        }
        alienSpawnJob = scope.launch {
            while (isActive) { delay(ALIEN_SPAWN_INTERVAL_MS); pendingAlienSpawn = true }
        }
        laserFireJob = scope.launch {
            while (isActive) { delay(LASER_BURST_INTERVAL_MS); pendingFire = true }
        }
        targetUpdateJob = scope.launch {
            while (isActive) { delay(TARGET_UPDATE_INTERVAL_MS); pendingAlienTargetUpdate = true }
        }
    }

    private fun cancelLoops() {
        gameLoopJob?.cancel(); gameLoopJob = null
        alienSpawnJob?.cancel(); alienSpawnJob = null
        laserFireJob?.cancel(); laserFireJob = null
        targetUpdateJob?.cancel(); targetUpdateJob = null
    }

    private fun tick() {
        val current = _state.value
        if (current.phase != GamePhase.RUNNING) return

        // Move ship
        val rawTiltX = tiltX - tiltBaseX
        val rawTiltY = tiltY - tiltBaseY

        val targetVelX = (rawTiltX * SPACESHIP_TILT_MULT).coerceIn(-SHIP_MAX_SPEED, SHIP_MAX_SPEED)
        val targetVelY = (rawTiltY * SPACESHIP_TILT_MULT).coerceIn(-SHIP_MAX_SPEED, SHIP_MAX_SPEED)

        // make sure the ship accelerates slowly
        velX += (targetVelX - velX) * SHIP_ACCEL
        velY += (targetVelY - velY) * SHIP_ACCEL

        // make sure the ship slowly stops
        if (kotlin.math.abs(rawTiltX) < 0.5f) velX *= SHIP_FRICTION
        if (kotlin.math.abs(rawTiltY) < 0.5f) velY *= SHIP_FRICTION

        shipX = (shipX + velX).coerceIn(0f, screenWidth - SPACESHIP_SIZE)
        shipY = (shipY + velY).coerceIn(0f, screenHeight - SPACESHIP_SIZE)

        //  Move lasers
        val movedLasers = current.lasers
            // minus because laser goes up (closer to 0)
            .map { it.copy(position = it.position.copy(y = it.position.y - LASER_SPEED)) }
            // remove lasers that are out of the screen
            .filter { it.position.y > -LASER_HEIGHT }

        //  Move aliens
        val movedAliens = current.aliens
            .map { it.copy(position = Offset(
                    x = it.position.x + it.direction.x * ALIEN_SPEED,
                    y = it.position.y + it.direction.y * ALIEN_SPEED
                )
            )
        }

        //  Collision detection (AABB) 
        val survivingLasers = movedLasers.toMutableList()
        val survivingAliens = movedAliens.toMutableList()
        var scoreGained = 0
        val lasersToRemove = mutableSetOf<Int>()
        val aliensToRemove = mutableSetOf<Int>()

        for (laser in survivingLasers) {
            for (alien in survivingAliens) {
                if (alien.id in aliensToRemove) continue
                if (aabbOverlap(laser.position, LASER_WIDTH, LASER_HEIGHT,
                        alien.position, ALIEN_SIZE, ALIEN_SIZE)) {
                    lasersToRemove.add(laser.id)
                    aliensToRemove.add(alien.id)
                    soundManager?.playDeath()
                    scoreGained++
                    break
                }
            }
        }
        survivingLasers.removeIf { it.id in lasersToRemove }
        survivingAliens.removeIf { it.id in aliensToRemove }

        val newScore = current.score + scoreGained

        if (pendingAlienTargetUpdate) {
            pendingAlienTargetUpdate = false
            val cx = shipX + SPACESHIP_SIZE  / 2f
            val cy = shipY + SPACESHIP_SIZE / 2f
            val iter = survivingAliens.listIterator()
            while (iter.hasNext()) {
                val alien = iter.next()
                iter.set(alien.copy(
                    direction = normalize(
                        dx = cx - (alien.position.x + ALIEN_SIZE / 2f),
                        dy = cy - (alien.position.y + ALIEN_SIZE / 2f)
                    )
                ))
            }
        }

        if (pendingAlienSpawn) {
            pendingAlienSpawn = false
            val spawnX = (Math.random() * (screenWidth - ALIEN_SIZE)).toFloat()
            val spawnY = 0f
            val cx = shipX + SPACESHIP_SIZE  / 2f
            val cy = shipY + SPACESHIP_SIZE / 2f
            val dir = normalize(
                dx = cx - (spawnX + ALIEN_SIZE / 2f),
                dy = cy - (spawnY + ALIEN_SIZE / 2f)
            )
            survivingAliens.add(
                Alien(id = nextAlienId++, position = Offset(spawnX, spawnY), direction = dir)
            )
        }

        if (pendingFire) {
            pendingFire = false
            val shipCentreX = shipX + SPACESHIP_SIZE  / 2f
            val shipTopY = shipY - LASER_HEIGHT
            soundManager?.playLaser()
            (-1..1).forEach { offset ->
                survivingLasers.add(
                    Laser(
                        id = nextLaserId++,
                        position = Offset(
                            x = shipCentreX - LASER_WIDTH / 2f + offset * BURST_SPREAD_PX,
                            y = shipTopY
                        )
                    )
                )
            }
        }

        val shipPos = Offset(shipX, shipY)

        //  Alien–ship collision -> death
        val dead = survivingAliens.any { alien ->
            aabbOverlap(alien.position, ALIEN_SIZE, ALIEN_SIZE,
                shipPos, SPACESHIP_SIZE, SPACESHIP_SIZE)
        }

        if (dead) {
            cancelLoops()
            _state.value = current.copy(
                spaceship = Spaceship(shipPos),
                lasers = survivingLasers,
                aliens = survivingAliens,
                score = newScore,
                phase = GamePhase.DEAD(newScore)
            )
            return
        }

        _state.value = current.copy(
            spaceship = Spaceship(shipPos),
            lasers = survivingLasers,
            aliens = survivingAliens,
            score = newScore
        )
    }

    // Normalize vector to unit vector (0<=x<=1) - for direction only
    private fun normalize(dx: Float, dy: Float): Offset {
        val mag = sqrt(dx * dx + dy * dy)
        return if (mag < 0.001f) Offset(0f, 1f) else Offset(dx / mag, dy / mag)
    }

    // (Axis-Aligned Bounding Box)
    private fun aabbOverlap(
        posA: Offset, wA: Float, hA: Float,
        posB: Offset, wB: Float, hB: Float
    ): Boolean = posA.x < posB.x + wB
            && posA.x + wA > posB.x
            && posA.y < posB.y + hB
            && posA.y + hA > posB.y
}