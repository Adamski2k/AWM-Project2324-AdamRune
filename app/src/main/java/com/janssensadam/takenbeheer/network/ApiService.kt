package com.janssensadam.takenbeheer.network

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val success: Boolean, val message: String)
data class Group(val name: String, val groep_id: Int)
data class GroupsResponse(val success: Boolean, val groups: List<Group>?)
data class CreateGroupRequest(val name: String, val username: String)
data class Task(
    val task_id: Int,
    val taskname: String,
    val datetime: String,
    val status_id: Int,
    val status: String,
    val group_name: String
)
data class TasksResponse(
    val data: List<Task>?
)
data class AddTaskRequest(val groep_id: Int, val taskname: String)
data class ProfileImageResponse(
    val status: String,
    val image: String?,
    val error: String?
)
data class UploadRequest(val username: String, val pfp: String)
data class UploadResponse(val status: String, val error: String?)
data class UpdateTaskStatusRequest(val task_id: Int, val status_id: Int)
data class AddUserToGroupRequest(val groep_id: Int, val username: String)
data class UpdateGroupNameRequest(val groep_id: Int, val name: String)
data class UpdateTaskGroupRequest(val task_id: Int, val groep_id: Int)
data class DeleteTaskRequest(val task_id: Int)
data class DeleteGroupRequest(val groep_id: Int)
interface ApiService {
    @POST("login.php")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("JouwGroepen.php")
    fun getGroups(@Body request: LoginRequest): Call<GroupsResponse>

    @POST("createGroep.php")
    fun createGroup(@Body request: CreateGroupRequest): Call<ResponseBody>

    @POST("getTasksTakenoverzicht.php")
    fun getTasks(): Call<TasksResponse>

    @POST("getFinishedTasks.php")
    fun getFinishedTasks(): Call<TasksResponse>

    @POST( "createTask.php")
    fun addTask(@Body request: AddTaskRequest): Call<ResponseBody>
    @GET("getpfp.php")
    fun getProfileImage(@Query("username") username: String): Call<ProfileImageResponse>
    @POST("uploadpfp.php")
    suspend fun uploadProfileImage(@Body requestBody: UploadRequest): UploadResponse
    @POST("updateTaskStatus.php")
    fun updateTaskStatus(@Body request: UpdateTaskStatusRequest): Call<ResponseBody>
    @POST("addUserToGroup.php")
    fun addUserToGroup(@Body request: AddUserToGroupRequest): Call<ResponseBody>
    @POST("updateGroupName.php")
    fun updateGroupName(@Body request: UpdateGroupNameRequest): Call<ResponseBody>
    @POST("updateTaskGroup.php")
    fun updateTaskGroup(@Body request: UpdateTaskGroupRequest): Call<ResponseBody>
    @POST("deleteTask.php")
    fun deleteTask(@Body request: DeleteTaskRequest): Call<ResponseBody>
    @POST("deleteGroup.php")
    fun deleteGroup(@Body request: DeleteGroupRequest): Call<ResponseBody>
    @POST("logout.php")
    fun logout(): Call<ResponseBody>
}