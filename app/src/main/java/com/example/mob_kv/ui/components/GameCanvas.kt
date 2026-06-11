package com.example.mob_kv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.mob_kv.game.Alien
import com.example.mob_kv.game.ALIEN_SIZE
import com.example.mob_kv.game.GameState
import com.example.mob_kv.game.LASER_HEIGHT
import com.example.mob_kv.game.LASER_WIDTH
import com.example.mob_kv.game.SPACESHIP_SIZE
import com.example.mob_kv.game.Spaceship
import com.example.mob_kv.ui.theme.AlienGreen
import com.example.mob_kv.ui.theme.DimStar
import com.example.mob_kv.ui.theme.HullGrey
import com.example.mob_kv.ui.theme.LaserRed
import com.example.mob_kv.ui.theme.ShipGlass

@Composable
fun GameCanvas(
    state       : GameState,
    onSizeReady : (width: Float, height: Float) -> Unit,
    modifier    : Modifier = Modifier
) {
    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        onSizeReady(size.width, size.height)

        state.lasers.forEach { drawLaser(it.position) }
        state.aliens.forEach { drawAlien(it) }
        drawSpaceship(state.spaceship)
    }
}

private fun DrawScope.drawLaser(pos: Offset) {
    // Glow layer
    drawRect(
        color = LaserRed.copy(alpha = 0.35f),
        topLeft = pos.copy(x = pos.x - 2f),
        size = Size(LASER_WIDTH + 4f, LASER_HEIGHT)
    )
    // Core
    drawRect(
        color = LaserRed,
        topLeft = pos,
        size = Size(LASER_WIDTH, LASER_HEIGHT)
    )
}

private fun DrawScope.drawAlien(alien: Alien) {
    val pos = alien.position
    val cx = pos.x + ALIEN_SIZE / 2f
    val cy = pos.y + ALIEN_SIZE / 2f
    // Glass
    drawCircle(
        color = ShipGlass,
        radius = ALIEN_SIZE * 0.22f,
        center = Offset(cx, cy - ALIEN_SIZE * 0.2f)
    )
    // Body
    drawOval(
        color = AlienGreen,
        topLeft = Offset(cx - ALIEN_SIZE * 0.35f, cy - ALIEN_SIZE * 0.25f),
        size = Size(ALIEN_SIZE * 0.7f, ALIEN_SIZE * 0.3f)
    )
}

private fun DrawScope.drawSpaceship(ship: Spaceship) {
    val l = ship.position.x
    val t = ship.position.y
    val w = SPACESHIP_SIZE
    val h = SPACESHIP_SIZE

    val exhaustColor = Color(0xFFFF6600.toInt()) // Orange engine glow

    // Main hull
    val triangle = Path().apply {
        moveTo(l + w / 2f, t)           // Nose
        lineTo(l + w, t + h * 0.8f)     // Right wing
        lineTo(l + w * 0.9f, t + h)     // Right bottom
        lineTo(l + w * 0.1f, t + h)     // Left bottom
        lineTo(l, t + h * 0.8f)         // Left wing
        close()
    }
    drawPath(triangle, color = DimStar)

    // Left wing detail
    drawRect(
        color = HullGrey,
        topLeft = Offset(l + w * 0.05f, t + h * 0.75f),
        size = Size(w * 0.2f, h * 0.15f)
    )
    // Right wing detail
    drawRect(
        color = HullGrey,
        topLeft = Offset(l + w * 0.75f, t + h * 0.75f),
        size = Size(w * 0.2f, h * 0.15f)
    )

    // Cockpit
    val cockpit = Path().apply {
        moveTo(l + w / 2f, t + h * 0.15f)
        lineTo(l + w * 0.65f, t + h * 0.45f)
        lineTo(l + w / 2f, t + h * 0.55f)
        lineTo(l + w * 0.35f, t + h * 0.45f)
        close()
    }
    drawPath(cockpit, color = ShipGlass)

    val flickerOffset = if ((System.currentTimeMillis() / 100) % 2 == 0L) 0f else h * 0.05f
    drawRect(
        color = exhaustColor,
        topLeft = Offset(l + w * 0.15f, t + h + flickerOffset),
        size = Size(w * 0.15f, h * 0.2f)
    )
    drawRect(
        color = exhaustColor.copy(alpha = 0.7f),
        topLeft = Offset(l + w * 0.35f, t + h + flickerOffset),
        size = Size(w * 0.3f, h * 0.15f)
    )
    drawRect(
        color = exhaustColor,
        topLeft = Offset(l + w * 0.7f, t + h + flickerOffset),
        size = Size(w * 0.15f, h * 0.2f)
    )
}
