package com.janssensadam.takenbeheer.models

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class ProfileViewModel : ViewModel() {
    var profileImage by mutableStateOf<String?>(null)
        private set

    fun updateProfileImage(image: String?) {
        profileImage = image
    }
}