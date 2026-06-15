package com.example.nit3213finalapp.data.api

import com.example.nit3213finalapp.data.model.DashboardResponse
import com.example.nit3213finalapp.data.model.LoginRequest
import com.example.nit3213finalapp.data.model.LoginResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("sydney/auth")
    fun login(
        @Body request: LoginRequest
    ): Call<LoginResponse>
    @GET("dashboard/{keypass}")
    fun getDashboard(
        @Path("keypass") keypass: String
    ): Call<DashboardResponse>
}