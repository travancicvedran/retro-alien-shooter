package com.example.mob_kv.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.mob_kv.viewmodel.ApodUiState

@Composable
fun ApodBackground(
    uiState: ApodUiState,
    fallback: @Composable () -> Unit = { StarfieldBackground() }
) {
    when (uiState) {
        is ApodUiState.Ready -> AsyncImage(
            model = uiState.imageUrl,
            contentDescription = "NASA APOD",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        else -> fallback()
    }
}