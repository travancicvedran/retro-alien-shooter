package com.example.mob_kv.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.mob_kv.data.GameEntry
import com.example.mob_kv.ui.components.HudText
import com.example.mob_kv.ui.components.RetroButton
import com.example.mob_kv.ui.components.StarfieldBackground
import com.example.mob_kv.ui.theme.CRTGreen
import com.example.mob_kv.ui.theme.DimStar
import com.example.mob_kv.ui.theme.GridLine
import com.example.mob_kv.ui.theme.LaserRed
import com.example.mob_kv.ui.theme.ShipGlass
import com.example.mob_kv.ui.theme.StarWhite
import com.example.mob_kv.ui.theme.WarnAmber
import com.example.mob_kv.viewmodel.LeaderboardUiState
import com.example.mob_kv.viewmodel.LeaderboardViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LeaderboardScreen(
    navController: NavController, leaderboardViewModel: LeaderboardViewModel
) {
    val uiState by leaderboardViewModel.uiState.collectAsStateWithLifecycle()

    StarfieldBackground {
        Column(modifier = Modifier.fillMaxSize()) {

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CRTGreen
                    )
                }
                HudText(
                    text = "LEADERBOARD",
                    size = 20,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            HorizontalDivider(color = GridLine, thickness = 1.dp)

            // Content
            when (val state = uiState) {
                is LeaderboardUiState.LOADING -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CRTGreen)
                    }
                }

                is LeaderboardUiState.ERROR -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            HudText(text = "ERROR LOADING DATA", color = LaserRed)
                            Spacer(Modifier.height(16.dp))
                            RetroButton(text = "RETRY", onClick = leaderboardViewModel::loadLeaderboard)
                        }
                    }
                }

                is LeaderboardUiState.SUCCESS -> {
                    LeaderboardContent(entries = state.entries)
                }
            }
        }
    }
}

@Composable
private fun LeaderboardContent(entries: List<GameEntry>) {
    Column(modifier = Modifier.fillMaxSize()) {

        // Column headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            HudText(text = "#", size = 12, color = DimStar, modifier = Modifier.weight(0.5f))
            HudText(text = "NICKNAME", size = 12, color = DimStar, modifier = Modifier.weight(2f))
            HudText(text = "SCORE", size = 12, color = DimStar, modifier = Modifier.weight(1f))
            HudText(text = "PLAYED AT", size = 12, color = DimStar, modifier = Modifier.weight(2f))
        }

        HorizontalDivider(
            color = CRTGreen.copy(alpha = 0.3f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                HudText(text = "NO RECORDS YET", color = DimStar)
            }
        } else {
            val dateFormat = SimpleDateFormat("dd.MM.yy - HH:mm", Locale.getDefault())
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(entries, key = { _, entry -> entry.id })
                {
                    index, entry ->
                    LeaderboardRow(rank = index + 1, entry = entry, dateFormat = dateFormat)
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank : Int,
    entry : GameEntry,
    dateFormat : SimpleDateFormat
) {
    val isFirst = rank == 1

    // Ranking visuals
    val rankColor = when (rank) {
        1 -> WarnAmber
        2 -> ShipGlass
        3 -> CRTGreen.copy(alpha = 0.8f)
        else -> DimStar
    }
    val nicknameColor = when (rank) {
        1 -> WarnAmber
        2 -> ShipGlass
        3 -> CRTGreen.copy(alpha = 0.8f)
        else -> StarWhite
    }
    val scoreColor = when (rank) {
        1 -> WarnAmber
        2 -> ShipGlass
        3 -> CRTGreen.copy(alpha = 0.8f)
        else -> CRTGreen
    }
    val fontSize = if (isFirst) 18.sp else 14.sp
    val rankFontSize = if (isFirst) 18.sp else 13.sp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (isFirst) 10.dp else 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$rank",
            modifier = Modifier.weight(0.5f),
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = rankFontSize,
                color = rankColor,
                fontWeight = FontWeight.Bold
            )
        )
        Row(
            modifier = Modifier.weight(2f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = entry.nickname.uppercase(),
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = fontSize,
                    color = nicknameColor,
                    fontWeight = if (isFirst) FontWeight.Black else FontWeight.Normal
                )
            )
            if (isFirst) {
                Text(
                    text  = " ★",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = fontSize,
                        color = WarnAmber,
                        fontWeight = FontWeight.Black
                    )
                )
            }
        }

        // Score
        Text(
            text = "${entry.score}",
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = fontSize,
                color = scoreColor,
                fontWeight = if (isFirst) FontWeight.Black else FontWeight.Bold
            )
        )

        // Date
        Text(
            text = dateFormat.format(entry.playedAt),
            modifier = Modifier.weight(2f),
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = if (isFirst) 13.sp else 12.sp,
                color = when (rank) {
                    1 -> WarnAmber.copy(alpha = 0.7f)
                    2 -> ShipGlass.copy(alpha = 0.7f)
                    3 -> CRTGreen.copy(alpha = 0.7f)
                    else -> DimStar
                }
            )
        )
    }
}