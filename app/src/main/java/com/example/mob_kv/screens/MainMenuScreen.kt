package com.example.mob_kv.screens

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mob_kv.data.UserProfile
import com.example.mob_kv.game.SPACESHIP_SIZE
import com.example.mob_kv.ui.components.RetroButton
import com.example.mob_kv.ui.components.StarfieldBackground
import com.example.mob_kv.ui.theme.CRTGreen
import com.example.mob_kv.ui.theme.DimStar
import com.example.mob_kv.ui.theme.HullGrey
import com.example.mob_kv.ui.theme.LaserRed
import com.example.mob_kv.ui.theme.ShipGlass
import com.example.mob_kv.ui.theme.WarnAmber
import com.example.mob_kv.viewmodel.LeaderboardViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

private data class ProfileState(val username: String = "", val isAdmin: Boolean = false)

@Composable
fun MainMenuScreen(navController: NavController, leaderboardViewModel: LeaderboardViewModel) {
    val activity = LocalActivity.current
    val auth = remember { FirebaseAuth.getInstance() }

    val slideProgress = remember { Animatable(0f) }
    var navigating by remember { mutableStateOf(false) }
    var columnHeightPx by remember { mutableIntStateOf(0) }

    // Fetch username and isAdmin
    val profile by produceState(initialValue = ProfileState()) {
        val uid = auth.currentUser?.uid ?: return@produceState
        try {
            val doc = FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .await()
            val userProfile = doc.toObject(UserProfile::class.java)
            value = ProfileState(
                // if exists -> username, otherwise null
                // if null -> ""
                username = userProfile?.username ?: "",
                isAdmin = userProfile?.isAdmin ?: false
            )
        } catch (e: Exception) {
            value = ProfileState()
        }
    }
    // start loading leaderboard so that it's ready when user switches to that screen
    LaunchedEffect(Unit) {
        leaderboardViewModel.loadLeaderboard()
    }

    LaunchedEffect(navigating) {
        if (!navigating) return@LaunchedEffect
        slideProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600, easing = FastOutLinearInEasing)
        )
        navController.navigate("game_screen")
    }

    val offsetYPx = (slideProgress.value * (columnHeightPx + 600)).roundToInt()

    StarfieldBackground {

        Box(modifier = Modifier.fillMaxSize()) {

            // Static ship
            Canvas(modifier = Modifier.fillMaxSize()){
                val l = size.width / 2f - SPACESHIP_SIZE / 2f
                val t = size.height * 0.85f
                val w = SPACESHIP_SIZE
                val h = SPACESHIP_SIZE

                val exhaustColor = Color(0xFFFF6600.toInt())

                val triangle = Path().apply {
                    moveTo(l + w / 2f, t)
                    lineTo(l + w,t + h * 0.8f)
                    lineTo(l + w * 0.9f, t + h)
                    lineTo(l + w * 0.1f, t + h)
                    lineTo(l,t + h * 0.8f)
                    close()
                }
                drawPath(triangle, color = DimStar)

                drawRect(
                    color = HullGrey,
                    topLeft = Offset(l + w * 0.05f, t + h * 0.75f),
                    size = Size(w * 0.2f, h * 0.15f)
                )

                drawRect(
                    color = HullGrey,
                    topLeft = Offset(l + w * 0.75f, t + h * 0.75f),
                    size = Size(w * 0.2f, h * 0.15f)
                )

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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(x = 0, y = offsetYPx) }
                    .alpha(1f - (slideProgress.value * 2f).coerceAtMost(1f))
            ) {
                // Top-right: username + logout
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 12.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AnimatedContent(
                        targetState = profile.username.isEmpty(),
                        transitionSpec = {
                            if (targetState) {
                                (fadeIn(tween(400)) togetherWith fadeOut(tween(300)))
                            } else {
                                (fadeIn(tween(400)) togetherWith fadeOut(tween(300)))
                            }
                        },
                        label = "username_transition"
                    ) { isEmpty ->
                        if (isEmpty) {
                            val shimmer by rememberInfiniteTransition(label = "skeleton")
                                .animateFloat(
                                    initialValue = 0.15f,
                                    targetValue = 0.4f,
                                    animationSpec = infiniteRepeatable(tween(700, easing = EaseInOut), RepeatMode.Reverse),
                                )
                            Box(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(CRTGreen.copy(alpha = shimmer))
                            )
                        } else {
                            Text(
                                text = profile.username.uppercase(),
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    letterSpacing = 1.sp,
                                    color = CRTGreen
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            auth.signOut()
                            navController.navigate("login_screen") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = LaserRed,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (profile.isAdmin) {
                    IconButton(
                        onClick = {
                            if (!navigating) navController.navigate("admin_dashboard_screen")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Admin Dashboard",
                            tint = CRTGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(horizontal = 40.dp)
                        .offset { IntOffset(x = 0, y = offsetYPx) }
                        .alpha(1f - (slideProgress.value * 2f).coerceAtMost(1f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val flicker = rememberInfiniteTransition(label = "title_flicker")
                    val titleAlpha by flicker.animateFloat(
                        initialValue = 0.75f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(tween(150), RepeatMode.Reverse),
                        label = "titleAlpha"
                    )

                    Text(
                        text = "RETRO\nALIEN\nSHOOTER",
                        modifier = Modifier.alpha(titleAlpha),
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 52.sp,
                            letterSpacing = 6.sp,
                            color = CRTGreen,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "▸ SAVE THE GALAXY ◂",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            letterSpacing = 3.sp,
                            color = DimStar
                        )
                    )

                    Spacer(Modifier.height(64.dp))

                    RetroButton(
                        text = "▶  PLAY",
                        onClick = { if (!navigating) navigating = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    )

                    Spacer(Modifier.height(20.dp))

                    RetroButton(
                        text = "✰  LEADERBOARD",
                        onClick = { if (!navigating) navController.navigate("leaderboard_screen") },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        glowColor = WarnAmber
                    )

                    Spacer(Modifier.height(20.dp))

                    RetroButton(
                        text = "✕  QUIT",
                        onClick = { if (!navigating) activity?.finish() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        glowColor = LaserRed
                    )
                }
            }
        }
    }
}