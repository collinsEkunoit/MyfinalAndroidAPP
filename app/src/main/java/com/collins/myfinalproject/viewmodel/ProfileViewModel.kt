package com.collins.myfinalproject.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.collins.myfinalproject.data.model.User
import com.collins.myfinalproject.data.repository.AuthRepository
import com.collins.myfinalproject.data.repository.StorageRepository
import com.collins.myfinalproject.data.repository.UserRepository
import com.collins.myfinalproject.data.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _userProfile = MutableStateFlow<Resource<User>>(Resource.Loading)
    val userProfile: StateFlow<Resource<User>> = _userProfile

    private val _updateState = MutableStateFlow<Resource<Unit>?>(null)
    val updateState: StateFlow<Resource<Unit>?> = _updateState

    init {
        fetchUserProfile()
    }

    fun fetchUserProfile() {
        val currentUser = authRepository.currentUser
        if (currentUser == null) {
            _userProfile.value = Resource.Error("Not logged in")
            return
        }

        viewModelScope.launch {
            val result = userRepository.getUserById(currentUser.id)
            if (result is Resource.Success && result.data != null) {
                _userProfile.value = Resource.Success(result.data)
            } else {
                _userProfile.value = Resource.Error("User data not found")
            }
        }
    }

    fun updateProfile(name: String, university: String, imageUri: Uri?) {
        val currentUser = authRepository.currentUser ?: return
        val currentData = (_userProfile.value as? Resource.Success)?.data ?: return

        viewModelScope.launch {
            _updateState.value = Resource.Loading
            
            var photoUrl = currentData.photoUrl
            if (imageUri != null) {
                val uploadResult = storageRepository.uploadProfilePhoto(imageUri, currentUser.id)
                if (uploadResult is Resource.Success) {
                    photoUrl = uploadResult.data
                }
            }

            val updatedUser = currentData.copy(
                name = name,
                university = university,
                photoUrl = photoUrl
            )

            val result = userRepository.updateUser(updatedUser)
            _updateState.value = result
            if (result is Resource.Success) {
                _userProfile.value = Resource.Success(updatedUser)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
