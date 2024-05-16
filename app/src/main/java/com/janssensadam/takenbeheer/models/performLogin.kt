package com.janssensadam.takenbeheer.models

import android.util.Log
import com.janssensadam.takenbeheer.network.RetrofitClient
import com.janssensadam.takenbeheer.network.LoginRequest
import com.janssensadam.takenbeheer.network.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

fun performLogin(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
    val loginRequest = LoginRequest(username, password)
    Log.d("performLogin", "Attempting login with username: $username")
    RetrofitClient.apiService.login(loginRequest).enqueue(object : Callback<LoginResponse> {
        override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
            Log.d("performLogin", "Received response: $response")
            if (response.isSuccessful) {
                val loginResponse = response.body()
                Log.d("performLogin", "Login successful: $loginResponse")
                if (loginResponse != null) {
                    onResult(loginResponse.success, loginResponse.message ?: "No message")
                } else {
                    Log.e("performLogin", "Login response is null")
                    onResult(false, "Login response is null")
                }
            } else {
                Log.e("performLogin", "Login failed with response: ${response.code()} - ${response.message()}")
                onResult(false, response.message())
            }
        }

        override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
            Log.e("performLogin", "Network error: ${t.message}", t)
            onResult(false, "Network error: ${t.message}")
        }
    })
}
