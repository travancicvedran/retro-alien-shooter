package com.example.mob_kv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mob_kv.data.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface AuthUiState {
    data object IDLE : AuthUiState
    data object LOADING : AuthUiState
    data object SUCCESS : AuthUiState
    data class ERROR(val message: String) : AuthUiState
}

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val usersCollection = firestore.collection("users")
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.IDLE)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun register(email: String, username: String, password: String) {
        _uiState.value = AuthUiState.LOADING
        viewModelScope.launch {
            try {
                // Create Firebase Auth account
                val result = auth
                    .createUserWithEmailAndPassword(email.trim(), password)
                    .await()

                val uid = result.user?.uid
                    ?: throw IllegalStateException("UID missing after registration")

                // Store public profile in Firestore (without password)
                val profile = UserProfile(
                    uid = uid,
                    username = username.trim(),
                    email = email.trim(),
                    isAdmin = false
                )
                usersCollection.document(uid).set(profile).await()

                _uiState.value = AuthUiState.SUCCESS

            } catch (e: FirebaseAuthWeakPasswordException) {
                _uiState.value = AuthUiState.ERROR("Password must be at least 6 characters")
            } catch (e: FirebaseAuthUserCollisionException) {
                _uiState.value = AuthUiState.ERROR("An account with this email already exists")
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                _uiState.value = AuthUiState.ERROR("Invalid email address")
            } catch (e: Exception) {
                _uiState.value = AuthUiState.ERROR(e.message ?: "Registration failed")
            }
        }
    }

    fun login(email: String, password: String) {
        _uiState.value = AuthUiState.LOADING
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email.trim(), password).await()
                _uiState.value = AuthUiState.SUCCESS

            } catch (e: FirebaseAuthInvalidUserException) {
                _uiState.value = AuthUiState.ERROR("No account found for this email")
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                _uiState.value = AuthUiState.ERROR("Incorrect password")
            } catch (e: Exception) {
                _uiState.value = AuthUiState.ERROR(e.message ?: "Login failed")
            }
        }
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.ERROR) _uiState.value = AuthUiState.IDLE
    }
}