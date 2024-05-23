package com.janssensadam.takenbeheer.network

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(val username: String, val password: String)
data class LoginResponse(val success: Boolean, val message: String)
data class Group(val name: String, val groep_id: Int)
data class GroupsResponse(val success: Boolean, val groups: List<Group>?)
data class CreateGroupRequest(val name: String, val username: String)

interface ApiService {
    @POST("login.php")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @POST("JouwGroepen.php")
    fun getGroups(@Body request: LoginRequest): Call<GroupsResponse>

    @POST("createGroep.php")
    fun createGroup(@Body request: CreateGroupRequest): Call<ResponseBody>
}