package com.janssensadam.takenbeheer.models

import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class LoginViewModel : ViewModel() {
    var username: String? by mutableStateOf(null)
        private set
    var password: String? by mutableStateOf(null)
        private set

    fun setLoginDetails(username: String, password: String) {
        this.username = username
        this.password = password
    }
}