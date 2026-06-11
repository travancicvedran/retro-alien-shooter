package com.example.mob_kv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mob_kv.data.GameEntry
import com.example.mob_kv.data.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface AdminUiState {
    data object LOADING : AdminUiState
    data object FORBIDDEN : AdminUiState
    data class ERROR(val message: String) : AdminUiState
    data class SUCCESS(
        val entries : List<GameEntry>,
        val editingEntry : GameEntry? = null,
        val isSubmitting : Boolean = false,
        val toast : String? = null
    ) : AdminUiState
}

class AdminDashboardViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val gamedata = db.collection("gamedata")
    private val users = db.collection("users")

    private val _uiState = MutableStateFlow<AdminUiState>(AdminUiState.LOADING)
    val uiState: StateFlow<AdminUiState> = _uiState

    init {
        checkAdminAndLoad()
    }

    fun checkAdminAndLoad() {
        _uiState.value = AdminUiState.LOADING
        viewModelScope.launch {
            try {
                val uid = auth.currentUser?.uid
                    ?: run { _uiState.value = AdminUiState.FORBIDDEN; return@launch }

                val profile = users.document(uid).get().await()
                    .toObject(UserProfile::class.java)

                if (profile?.isAdmin != true) {
                    _uiState.value = AdminUiState.FORBIDDEN
                    return@launch
                }

                loadEntries()
            } catch (e: Exception) {
                _uiState.value = AdminUiState.ERROR(e.localizedMessage ?: "Unknown ERROR")
            }
        }
    }

    private suspend fun loadEntries() {
        // READ
        val entries = gamedata
            .orderBy("score", Query.Direction.DESCENDING)
            .get()
            .await()
            .toObjects(GameEntry::class.java)

        // Preserve any open editor but refresh the list
        val current = _uiState.value
        val editing = (current as? AdminUiState.SUCCESS)?.editingEntry
        _uiState.value = AdminUiState.SUCCESS(entries = entries, editingEntry = editing)
    }

    // Open editor pre-filled with entry, or blank for a new entry
    fun openEditor(entry: GameEntry? = null) {
        withSuccess { state ->
            _uiState.value = state.copy(
                editingEntry = entry ?: GameEntry()   // blank = new
            )
        }
    }

    fun closeEditor() {
        withSuccess { state -> _uiState.value = state.copy(editingEntry = null) }
    }

    // CRUD
    fun saveEntry(entry: GameEntry) {
        withSuccess { state ->
            _uiState.value = state.copy(isSubmitting = true)
            viewModelScope.launch {
                try {
                    if (entry.id.isBlank()) {
                        // CREATE
                        gamedata.add(entry).await()
                    } else {
                        // UPDATE
                        gamedata.document(entry.id).set(entry).await()
                    }
                    loadEntries()
                    showToast("Entry saved.")
                } catch (e: Exception) {
                    showToast("Save failed: ${e.localizedMessage}")
                } finally {
                    withSuccess { s2 ->
                        _uiState.value = s2.copy(isSubmitting = false, editingEntry = null)
                    }
                }
            }
        }
    }

    fun deleteEntry(entry: GameEntry) {
        if (entry.id.isBlank()) return
        withSuccess { state ->
            _uiState.value = state.copy(isSubmitting = true)
            viewModelScope.launch {
                try {
                    // DELETE
                    gamedata.document(entry.id).delete().await()
                    loadEntries()
                    showToast("Entry deleted")
                } catch (e: Exception) {
                    showToast("Delete failed: ${e.localizedMessage}")
                } finally {
                    withSuccess { s2 ->
                        _uiState.value = s2.copy(isSubmitting = false)
                    }
                }
            }
        }
    }

    // Toast

    fun clearToast() {
        withSuccess { state -> _uiState.value = state.copy(toast = null) }
    }

    private fun showToast(msg: String) {
        withSuccess { state -> _uiState.value = state.copy(toast = msg) }
    }

    // Helper

    private inline fun withSuccess(block: (AdminUiState.SUCCESS) -> Unit) {
        (_uiState.value as? AdminUiState.SUCCESS)?.let(block)
    }
}