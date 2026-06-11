package com.example.mob_kv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mob_kv.data.GameEntry
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface LeaderboardUiState {
    data object LOADING : LeaderboardUiState
    data class SUCCESS(val entries: List<GameEntry>, val highScore: Int) : LeaderboardUiState
    data class ERROR(val message: String) : LeaderboardUiState
}

class LeaderboardViewModel : ViewModel() {

    private val collection = FirebaseFirestore.getInstance().collection("gamedata")
    private val _uiState = MutableStateFlow<LeaderboardUiState>(LeaderboardUiState.LOADING)
    val uiState: StateFlow<LeaderboardUiState> = _uiState

    init {
        loadLeaderboard()
    }

    fun loadLeaderboard() {
        _uiState.value = LeaderboardUiState.LOADING
        viewModelScope.launch {
            try {
                val entries = collection
                    .orderBy("score", Query.Direction.DESCENDING)
                    .get()
                    .await()
                    .toObjects(GameEntry::class.java)

                val highScore = collection
                    .orderBy("score", Query.Direction.DESCENDING)
                    .limit(1)
                    .get()
                    .await()
                    .toObjects(GameEntry::class.java)
                    .firstOrNull()?.score ?: 0

                _uiState.value = LeaderboardUiState.SUCCESS(entries, highScore)
            } catch (e: Exception) {
                _uiState.value = LeaderboardUiState.ERROR(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}