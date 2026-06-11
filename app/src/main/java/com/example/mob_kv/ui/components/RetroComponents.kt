package com.example.mob_kv.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mob_kv.ui.theme.CRTGreen
import com.example.mob_kv.ui.theme.DeepNavy
import com.example.mob_kv.ui.theme.DimStar
import com.example.mob_kv.ui.theme.GridLine
import com.example.mob_kv.ui.theme.HullGrey
import com.example.mob_kv.ui.theme.LaserRed
import com.example.mob_kv.ui.theme.SpaceBlack
import com.example.mob_kv.ui.theme.StarWhite
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun RetroButton(
    text : String,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    glowColor : Color    = CRTGreen,
    enabled : Boolean  = true
) {
    // Pulsing alpha for the glow animation
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(0.dp),
        modifier = modifier
            .border(BorderStroke(2.dp, glowColor.copy(alpha = glowAlpha))),
        colors = ButtonDefaults.buttonColors(
            containerColor = HullGrey,
            contentColor = glowColor,
            disabledContainerColor = DeepNavy,
            disabledContentColor = DimStar
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 2.sp
            ),
            maxLines = 1
        )
    }
}

private data class Star(val x: Float, val y: Float, val size: Float, val alpha: Float)

@Composable
fun StarfieldBackground(
    modifier : Modifier = Modifier,
    starCount : Int = 120,
    content : @Composable BoxScope.() -> Unit = {}
) {
    val stars = remember {
        val random = Random(12345L) // Fixed seed -> stars don't move
        List(starCount) {
            Star(
                x = random.nextFloat(),
                y = random.nextFloat(),
                size = random.nextFloat() * 2.5f + 0.5f,
                alpha = random.nextFloat() * 0.8f + 0.2f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .drawBehind {
                drawRetroGrid(this)

                stars.forEach { star ->
                    drawCircle(
                        color = StarWhite.copy(alpha = star.alpha),
                        radius = star.size,
                        center = Offset(star.x * size.width, star.y * size.height)
                    )
                }
            },
        content = content
    )
}

private fun drawRetroGrid(scope: DrawScope) {
    val w = scope.size.width
    val h = scope.size.height
    val gridColor = GridLine

    // Horizontal scan lines
    val gridTop = h * 0.7f
    val step = (h - gridTop) / 6f
    for (i in 0..6) {
        val y = gridTop + i * step
        // Lines fade out towards the horizon
        val alpha = 0.15f + (i.toFloat() / 6f) * 0.25f
        scope.drawLine(
            color = gridColor.copy(alpha = alpha),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1f
        )
    }
    // Vertical perspective lines converging to a vanishing point at center
    val vanishX = w / 2f
    val vertCount = 10
    for (i in 0..vertCount) {
        val xBottom = (i.toFloat() / vertCount) * w
        scope.drawLine(
            color = gridColor.copy(alpha = 0.18f),
            start = Offset(vanishX, gridTop),
            end = Offset(xBottom, h),
            strokeWidth = 1f
        )
    }
}

@Composable
fun HudText(
    text : String,
    modifier : Modifier = Modifier,
    color : Color = CRTGreen,
    size : Int = 16
) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = size.sp,
            color = color,
            letterSpacing = 1.sp
        )
    )
}

// used as pause/death windows
@Composable
fun RetroPanel(
    modifier : Modifier = Modifier,
    padding : Dp = 24.dp,
    content : @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(SpaceBlack.copy(alpha = 0.92f))
            .border(BorderStroke(2.dp, CRTGreen)),
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.padding(padding)) {
            content()
        }
    }
}

@Composable
fun RetroAuthTextField(
    modifier : Modifier = Modifier,
    value : String,
    onValueChange : (String) -> Unit,
    placeholder : String,
    isPassword : Boolean = false,
    isError : Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        isError = isError,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else
            androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CRTGreen,
            unfocusedBorderColor = CRTGreen.copy(alpha = 0.4f),
            errorBorderColor = LaserRed,
            cursorColor = CRTGreen,
            focusedTextColor = StarWhite,
            unfocusedTextColor = StarWhite,
            errorTextColor = LaserRed
        ),
        textStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        ),
        placeholder = {
            Text(
                text = placeholder,
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = CRTGreen.copy(alpha = 0.35f)
                )
            )
        },
        // Turn off autocorrect for keyboards
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Unspecified,
            autoCorrectEnabled = !isPassword,
            keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
            imeAction = ImeAction.Done,
            platformImeOptions = null,
            showKeyboardOnFocus = null,
            hintLocales = null
        )
    )
}

@Composable
fun RetroAdminTextField(
    label         : String,
    value         : String,
    onValueChange : (String) -> Unit,
    keyboardType  : KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = {
            Text(
                text  = label,
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize   = 11.sp,
                    color      = DimStar
                )
            )
        },
        textStyle     = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize   = 14.sp,
            color      = StarWhite
        ),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier        = Modifier.fillMaxWidth(),
        colors          = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = CRTGreen,
            unfocusedBorderColor = GridLine,
            cursorColor          = CRTGreen,
            focusedLabelColor    = CRTGreen,
            unfocusedLabelColor  = DimStar
        ),
        singleLine = true
    )
}

@Composable
fun RetroToastBanner(message: String, onDismiss: () -> Unit) {
    LaunchedEffect(message) {
        delay(2500)
        onDismiss()
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.85f))
            .border(BorderStroke(1.dp, CRTGreen))
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        HudText(text = message, color = CRTGreen, size = 13)
    }
}