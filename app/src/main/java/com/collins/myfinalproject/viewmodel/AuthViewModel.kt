package com.collins.myfinalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.User
import io.github.jan.supabase.auth.user.UserInfo
import com.collins.myfinalproject.data.repository.AuthRepository
import com.collins.myfinalproject.data.repository.UserRepository
import com.collins.myfinalproject.data.repository.StorageRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<AuthState>(AuthState.Idle)
    val loginState: StateFlow<AuthState> = _loginState

    private val _registerState = MutableStateFlow<AuthState>(AuthState.Idle)
    val registerState: StateFlow<AuthState> = _registerState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = AuthState.Loading
            val result = authRepository.login(email.trim(), password)
            when (result) {
                is Resource.Success -> _loginState.value = AuthState.Success
                is Resource.Error -> _loginState.value = AuthState.Error(result.message)
                else -> _loginState.value = AuthState.Idle
            }
        }
    }

    fun register(user: User, password: String) {
        viewModelScope.launch {
            _registerState.value = AuthState.Loading
            val authResult = authRepository.register(user.email.trim(), password)
            when (authResult) {
                is Resource.Success -> {
                    val userId = authResult.data.id
                    val newUser = user.copy(userId = userId)
                    val userResult = userRepository.createUser(newUser)
                    when (userResult) {
                        is Resource.Success -> _registerState.value = AuthState.Success
                        is Resource.Error -> _registerState.value = AuthState.Error(userResult.message)
                        else -> _registerState.value = AuthState.Idle
                    }
                }
                is Resource.Error -> _registerState.value = AuthState.Error(authResult.message)
                else -> _registerState.value = AuthState.Idle
            }
        }
    }

    fun resetLoginState() {
        _loginState.value = AuthState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = AuthState.Idle
    }
}
