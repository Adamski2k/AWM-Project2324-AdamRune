package com.janssensadam.takenbeheer.network

import android.content.Context
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

fun createGroup(context: Context, groupName: String, username: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
    val request = CreateGroupRequest(name = groupName, username = username)
    RetrofitClient.apiService.createGroup(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            if (response.isSuccessful) {
                onSuccess()
            } else {
                onFailure("Failed to create group: ${response.message()}")
            }
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onFailure("Network error: ${t.message}")
        }
    })
}

fun addTask(context: Context, groepId: Int, taskName: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
    val request = AddTaskRequest(groep_id = groepId, taskname = taskName)
    RetrofitClient.apiService.addTask(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            if (response.isSuccessful) {
                onSuccess()
            } else {
                onFailure("Failed to add task: ${response.message()}")
            }
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onFailure("Network error: ${t.message}")
        }
    })
}

fun fetchProfileImage(context: Context, username: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
    RetrofitClient.apiService.getProfileImage(username).enqueue(object : Callback<ProfileImageResponse> {
        override fun onResponse(call: Call<ProfileImageResponse>, response: Response<ProfileImageResponse>) {
            if (response.isSuccessful) {
                val profileImageResponse = response.body()
                if (profileImageResponse?.status == "success") {
                    profileImageResponse.image?.let {
                        onSuccess(it)
                    } ?: onFailure("No image found")
                } else {
                    onFailure(profileImageResponse?.error ?: "Unknown error")
                }
            } else {
                onFailure("Failed to fetch profile image: ${response.message()}")
            }
        }

        override fun onFailure(call: Call<ProfileImageResponse>, t: Throwable) {
            onFailure("Network error: ${t.message}")
        }
    })
}