package com.example.mob_kv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mob_kv.data.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface ApodUiState {
    data object Loading : ApodUiState
    data class  Ready(val imageUrl: String) : ApodUiState
    data object Fallback : ApodUiState
}

class ApodViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ApodUiState>(ApodUiState.Loading)
    val uiState: StateFlow<ApodUiState> = _uiState

    init { loadApod() }

    private fun loadApod() {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getApod()
                _uiState.value = if (response.mediaType == "image") {
                    ApodUiState.Ready(response.url)
                } else {
                    ApodUiState.Fallback
                }
            } catch (e: Exception) {
                _uiState.value = ApodUiState.Fallback
            }
        }
    }
}