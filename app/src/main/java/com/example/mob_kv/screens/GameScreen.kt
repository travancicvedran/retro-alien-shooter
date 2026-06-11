package com.example.mob_kv.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mob_kv.data.UserProfile
import com.example.mob_kv.game.GamePhase
import com.example.mob_kv.ui.components.ApodBackground
import com.example.mob_kv.ui.components.GameCanvas
import com.example.mob_kv.ui.components.HudText
import com.example.mob_kv.ui.components.RetroButton
import com.example.mob_kv.ui.components.RetroPanel
import com.example.mob_kv.ui.theme.CRTGreen
import com.example.mob_kv.ui.theme.LaserRed
import com.example.mob_kv.ui.theme.StarWhite
import com.example.mob_kv.viewmodel.ApodViewModel
import com.example.mob_kv.viewmodel.GameViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun GameScreen(navController: NavController, apodViewModel: ApodViewModel) {
    val viewModel: GameViewModel = viewModel()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()

    LaunchedEffect(gameState.phase) {
        if (gameState.phase == GamePhase.IDLE) {
            delay(500L)
            viewModel.startGame()
        }
    }

    // Stop sensor when leaving the screen
    DisposableEffect(Unit) {
        onDispose { viewModel.quitGame() }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        val apodState by apodViewModel.uiState.collectAsStateWithLifecycle()
        ApodBackground(uiState = apodState)

        GameCanvas(
            state = gameState,
            onSizeReady = viewModel::onScreenSize,
            modifier = Modifier.fillMaxSize()
        )

        // HUD
        when (gameState.phase) {
            is GamePhase.RUNNING, is GamePhase.PAUSED -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudText(text = "SCORE: ${gameState.score}", size = 18)
                    IconButton(onClick = viewModel::pauseGame) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Pause",
                            tint = CRTGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            else -> Unit
        }

        if (gameState.phase == GamePhase.PAUSED) {
            PauseDialog(
                onResume = viewModel::resumeGame,
                onQuit = {
                    viewModel.quitGame()
                    navController.popBackStack()
                }
            )
        }

        val deadPhase = gameState.phase as? GamePhase.DEAD
        if (deadPhase != null) {
            DeathDialog(
                finalScore = deadPhase.finalScore,
                onSubmit = { nickname ->
                    viewModel.submitScore(nickname, deadPhase.finalScore) {
                        navController.popBackStack()
                    }
                },
                onDecline  = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun PauseDialog(onResume: () -> Unit, onQuit: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        RetroPanel {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HudText(text = " PAUSED ", size = 20)
                Spacer(Modifier.height(8.dp))
                RetroButton(
                    text = "▶  UNPAUSE",
                    onClick = onResume,
                    modifier = Modifier.width(200.dp)
                )
                RetroButton(
                    text = "✕  QUIT",
                    onClick = onQuit,
                    glowColor = LaserRed,
                    modifier = Modifier.width(200.dp)
                )
            }
        }
    }
}

@Composable
private fun DeathDialog(finalScore: Int, onSubmit: (String) -> Unit, onDecline: () -> Unit) {
    val username by produceState(initialValue = "") {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@produceState
        try {
            val doc = FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .await()
            value = doc.toObject(UserProfile::class.java)?.username ?: ""
        } catch (e: Exception) {
            value = ""
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        RetroPanel(padding = 28.dp) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HudText(text = "GAME OVER", size = 22, color = LaserRed)
                HudText(text = "SCORE: $finalScore", size = 18)

                if (username.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    HudText(text = "USERNAME: ${username.uppercase()}", size = 13, color = StarWhite)
                }

                Spacer(Modifier.height(4.dp))

                RetroButton(
                    text = "★  SUBMIT SCORE",
                    onClick = { if (username.isNotEmpty()) onSubmit(username) },
                    modifier = Modifier.fillMaxWidth()
                )
                RetroButton(
                    text = "✕  TOO ASHAMED",
                    onClick = onDecline,
                    glowColor = LaserRed,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}