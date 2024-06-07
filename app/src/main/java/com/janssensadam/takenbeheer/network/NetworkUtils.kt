package com.janssensadam.takenbeheer.network

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import org.json.JSONObject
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

fun addTask(groepId: Int, taskName: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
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

fun fetchProfileImage(username: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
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

fun uploadProfileImage(
    username: String,
    imageData: String,
    onSuccess: () -> Unit,
    onFailure: (String) -> Unit
) {
    val request = UploadRequest(username = username, pfp = imageData)
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val response = RetrofitClient.apiService.uploadProfileImage(request)
            if (response.status == "success") {
                onSuccess()
            } else {
                onFailure(response.error ?: "Unknown error")
            }
        } catch (e: Exception) {
            onFailure("Network error: ${e.message}")
        }
    }
}

fun addUserToGroup(context: Context, groepId: Int, username: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
    val request = AddUserToGroupRequest(groep_id = groepId, username = username)
    RetrofitClient.apiService.addUserToGroup(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            if (response.isSuccessful) {
                val responseBody = response.body()?.string()
                val jsonResponse = JSONObject(responseBody)
                val status = jsonResponse.optString("status")
                val error = jsonResponse.optString("error")

                if (status == "ok") {
                    onSuccess()
                } else {
                    onFailure(error)
                }
            } else {
                onFailure("Failed to add user to group: ${response.message()}")
            }
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onFailure("Network error: ${t.message}")
        }
    })
}

fun updateGroupName(context: Context, groepId: Int, groupName: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
    val request = UpdateGroupNameRequest(groep_id = groepId, name = groupName)
    RetrofitClient.apiService.updateGroupName(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            if (response.isSuccessful) {
                onSuccess()
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Unknown error"
                onFailure("Failed to update group name: $errorMessage")
            }
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onFailure("Network error: ${t.message}")
        }
    })
}

fun updateTaskGroup(taskId: Int, groupId: Int, onResult: (Boolean) -> Unit) {
    val request = UpdateTaskGroupRequest(task_id = taskId, groep_id = groupId)
    RetrofitClient.apiService.updateTaskGroup(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            onResult(response.isSuccessful)
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onResult(false)
        }
    })
}

fun deleteTask(taskId: Int, onResult: (Boolean) -> Unit) {
    val request = DeleteTaskRequest(task_id = taskId)
    RetrofitClient.apiService.deleteTask(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            onResult(response.isSuccessful)
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onResult(false)
        }
    })
}

fun deleteGroup(groepId: Int, onResult: (Boolean) -> Unit) {
    val request = DeleteGroupRequest(groep_id = groepId)
    RetrofitClient.apiService.deleteGroup(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            onResult(response.isSuccessful)
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onResult(false)
        }
    })
}

fun logout(onResult: (Boolean) -> Unit) {
    RetrofitClient.apiService.logout().enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            onResult(response.isSuccessful)
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onResult(false)
        }
    })
}
